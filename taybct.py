#!/usr/bin/env python3
"""Spring TayBct 本地开发 CLI（最小集）。

命令：
    python taybct.py init    初始化本地开发环境：轮换证书/密钥（首次）+ docker compose 起中间件 + 导入 Nacos 配置 / 数据库脚本
    python taybct.py run     本地构建并启动应用（后台运行，日志写入 logs/run/）
    python taybct.py run --stop   停止由 run 启动的进程
    python taybct.py verify  提交前门禁：规约文件 / 同包同名检查 / 版本一致性 / compose 与兼容矩阵一致性 / 证书密钥
    python taybct.py keys status  查看证书/密钥是否仍为脚手架公开默认值
    python taybct.py keys rotate  重新生成项目专属 RSA/SM2/JWT 证书与 SM3/SM4 密钥，并重置 sys_user 密码
    python taybct.py images save  导出中间件镜像为离线 tar（默认 .taybct/images/）
    python taybct.py images load  导入离线镜像 tar
    python taybct.py doctor      只读体检：环境 / 规约 / 中间件 / 端口 / 密钥，给出修复建议（--deep 深探连通性，--json 机器可读）
    python taybct.py upgrade --to <x.y.z>  升级项目框架版本（同步 pom / gradle 版本与 spec 元数据并输出迁移项；--dry-run 只预览）
    python taybct.py handover    生成项目交付说明 HANDOVER.md（--zip 打包 zip，--json 机器可读）

可选中间件（init --with，逗号分隔）：
    mq（rabbitmq）、es（elasticsearch）、logstash/elk（elasticsearch + logstash，同步 api_log 表到
    taybct_api_log 索引）、rustfs（RustFS 对象存储）

说明：
    - 仅面向本地开发态（L3）；不连接、不操作生产环境。
    - init 会读取 spec/framework-spec.json 判断脚手架（cloud / single），
      中间件定义在项目根目录 docker-compose.yml。
    - 若本机端口已被其他服务占用，init 会跳过对应容器并复用现有服务。
    - 镜像已在本地时直接复用；缺失时按 --registry / 环境变量 TAYBCT_IMAGE_REGISTRY →
      Docker 已配置镜像源 → registry-1.docker.io 直连 的顺序尝试拉取并打标为标准镜像名。
      内网/离线环境请在联网机器执行 images save，在目标机 images load 后 init --no-pull。
    - 脚手架随附的 rsa.jks / jwt.jks / sm2.jks / sm3.key / sm4.key 属于公开默认密钥，任何人可解密或伪造。
      首次 init 检测到仍在使用默认值时会自动调用 GenKeys#rotate 轮换为项目专属密钥（需要 Maven），
      并同步重新加密配置中的 ENC(...) 密文、把所有 sys_user 用户密码重置为 SM3(默认密码) 再 SM4 加密
      （默认密码 123456，可用 --default-password 指定；已初始化的本地 PostgreSQL 也会同步更新）。
      如确需保留默认密钥（仅限本机临时调试）可加 --keep-keys，verify 会给出警告。
"""

import argparse
import base64
import hashlib
import json
import os
import re
import shutil
import signal
import socket
import sqlite3
import struct
import subprocess
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
import zipfile
from pathlib import Path

SCRIPT_DIR = Path(__file__).resolve().parent
STATE_DIR = ".taybct"
RUN_STATE_FILE = "run.json"

SERVICE_PORTS = {
    "nacos": 8848,
    "postgres": 5432,
    "redis": 6379,
    "rabbitmq": 5672,
    "elasticsearch": 9200,
    "logstash": 9600,
    "rustfs": 19000,
}
SCAFFOLD_SERVICES = {
    "cloud": ["nacos", "postgres", "redis"],
    "single": ["postgres", "redis"],
}
COMPOSE_SERVICE_NAME = {
    "postgresql": "postgres",
    "postgres": "postgres",
    "nacos": "nacos",
    "redis": "redis",
    "rabbitmq": "rabbitmq",
}

NACOS_BASE = "http://127.0.0.1:8848/nacos"
NACOS_NAMESPACE = "taybct-3-5-x"
NACOS_GROUP = "dev"

PG_DB = "taybct"
PG_USER = "postgres"
PG_PASSWORD = "password"

CLOUD_MODULES = {
    "gateway": ("gateway", "*-gateway", 9102),
    "auth": ("auth", "*-auth", 9000),
    "module-system": ("module-system", "*-modules/*-module-system", 8101),
    "admin-websocket": ("admin-websocket", "*-admin/*-admin-websocket", 8003),
}
DEFAULT_CLOUD_MODULES = "gateway,auth,module-system,admin-websocket"

KEY_FILE_NAMES = ("jwt.jks", "rsa.jks", "sm2.jks", "sm3.key", "sm4.key")
KEY_MANIFEST = "_ini/keys/bundled-fingerprints.json"
DEFAULT_USER_PASSWORD = "123456"
KEY_VALIDITY_DAYS = 3650
KEY_STATE_FILE = "keys.json"
PORTS_STATE_FILE = "ports.json"

# 各中间件发布到宿主机的端口：(映射键, 默认宿主机端口, 容器内端口)
SERVICE_PUBLISHED = {
    "nacos": [("nacos", 8848, 8848), ("nacos_grpc", 9848, 9848), ("nacos_console", 8080, 8080)],
    "postgres": [("postgres", 5432, 5432)],
    "redis": [("redis", 6379, 6379)],
    "rabbitmq": [("rabbitmq", 5672, 5672), ("rabbitmq_mgmt", 15672, 15672)],
    "elasticsearch": [("elasticsearch", 9200, 9200)],
    "logstash": [("logstash", 9600, 9600)],
    "rustfs": [("rustfs", 19000, 9000), ("rustfs_console", 19001, 9001)],
}
PORT_ENV_KEYS = {
    "nacos": "TAYBCT_NACOS_PORT",
    "nacos_grpc": "TAYBCT_NACOS_GRPC_PORT",
    "nacos_console": "TAYBCT_NACOS_CONSOLE_PORT",
    "postgres": "TAYBCT_POSTGRES_PORT",
    "redis": "TAYBCT_REDIS_PORT",
    "rabbitmq": "TAYBCT_RABBITMQ_PORT",
    "rabbitmq_mgmt": "TAYBCT_RABBITMQ_MGMT_PORT",
    "elasticsearch": "TAYBCT_ES_PORT",
    "logstash": "TAYBCT_LOGSTASH_PORT",
    "rustfs": "TAYBCT_RUSTFS_PORT",
    "rustfs_console": "TAYBCT_RUSTFS_CONSOLE_PORT",
}
DEFAULT_PUBLISHED_PORTS = {
    key: default_host for items in SERVICE_PUBLISHED.values() for key, default_host, _cport in items
}


def log(msg):
    print("[taybct] " + msg, flush=True)


def fail(msg, code=1):
    print("[taybct] ERROR: " + msg, file=sys.stderr, flush=True)
    sys.exit(code)


def find_project_root(explicit=None):
    candidates = []
    if explicit:
        candidates.append(Path(explicit).resolve())
    candidates.append(Path.cwd())
    candidates.append(SCRIPT_DIR)
    for c in candidates:
        if (c / "spec" / "framework-spec.json").is_file():
            return c
    return None


def load_project(explicit=None):
    root = find_project_root(explicit)
    if root is None:
        fail("未找到项目根目录：请确认当前目录包含 spec/framework-spec.json（或在任意目录用 --dir 指定）")
    try:
        spec = json.loads((root / "spec" / "framework-spec.json").read_text(encoding="utf-8"))
    except Exception as e:
        fail("解析 spec/framework-spec.json 失败: %s" % e)
    scaffold = spec.get("framework", {}).get("scaffold")
    if scaffold not in ("cloud", "single"):
        fail("spec/framework-spec.json 中 framework.scaffold 必须是 cloud 或 single，实际: %r" % scaffold)
    return root, scaffold, spec


def project_version(root):
    pom = root / "pom.xml"
    if pom.is_file():
        text = pom.read_text(encoding="utf-8", errors="ignore")
        m = re.search(r"<artifactId>[^<]+</artifactId>\s*<version>([^<$]+)</version>", text)
        if m:
            return m.group(1).strip()
    return ""


def framework_version(root, spec=None):
    """读取项目的框架版本（spring-taybct-tools.version，生成项目中与业务版本无关）。"""
    pom = root / "pom.xml"
    if pom.is_file():
        text = pom.read_text(encoding="utf-8", errors="ignore")
        m = re.search(r"<spring-taybct-tools\.version>\s*([^<\s]+)\s*</spring-taybct-tools\.version>", text)
        if m:
            return m.group(1).strip()
    gp = root / "gradle.properties"
    if gp.is_file():
        text = gp.read_text(encoding="utf-8", errors="ignore")
        m = re.search(r"(?m)^taybct-project\.spring-taybct-tools\.version=(\S+)", text)
        if m:
            return m.group(1).strip()
    if spec:
        return (spec.get("framework") or {}).get("version", "")
    return ""


# ---------------------------------------------------------------------------
# 通用工具
# ---------------------------------------------------------------------------

def run_capture(cmd, cwd=None, input_bytes=None, timeout=None, env=None):
    try:
        return subprocess.run(
            cmd, cwd=str(cwd) if cwd else None, input=input_bytes,
            stdout=subprocess.PIPE, stderr=subprocess.PIPE, timeout=timeout,
            env=env,
        )
    except FileNotFoundError:
        return None
    except subprocess.TimeoutExpired as e:
        out = e.stdout or b""
        err = e.stderr or b""
        return subprocess.CompletedProcess(cmd, 124, out, err)


def decode(b):
    if b is None:
        return ""
    if isinstance(b, str):
        return b
    return b.decode("utf-8", errors="replace")


def port_open(port, host="127.0.0.1", timeout=1.0):
    try:
        with socket.create_connection((host, port), timeout=timeout):
            return True
    except OSError:
        return False


def redis_ping(port=6379):
    try:
        with socket.create_connection(("127.0.0.1", port), timeout=1.5) as s:
            s.settimeout(1.5)
            s.sendall(b"PING\r\n")
            return b"PONG" in s.recv(64)
    except OSError:
        return False


def http_request(url, form=None, method=None, timeout=10):
    data = None
    headers = {}
    if form is not None:
        data = urllib.parse.urlencode(form).encode("utf-8")
        headers["Content-Type"] = "application/x-www-form-urlencoded"
    req = urllib.request.Request(url, data=data, method=method or ("POST" if data is not None else "GET"), headers=headers)
    try:
        with urllib.request.urlopen(req, timeout=timeout) as resp:
            return resp.status, resp.read().decode("utf-8", errors="replace")
    except urllib.error.HTTPError as e:
        try:
            body = e.read().decode("utf-8", errors="replace")
        except Exception:
            body = ""
        return e.code, body
    except Exception as e:  # noqa: BLE001
        return 0, str(e)


def docker_available(need_compose=True):
    if not shutil.which("docker"):
        return False, "未找到 docker 命令，请先安装并启动 Docker Desktop"
    p = run_capture(["docker", "info"], timeout=20)
    if p is None or p.returncode != 0:
        return False, "Docker 未运行，请先启动 Docker Desktop"
    if need_compose:
        p = run_capture(["docker", "compose", "version"], timeout=20)
        if p is None or p.returncode != 0:
            return False, "未找到 docker compose（需要 Docker Compose v2）"
    return True, ""


def container_running(name):
    p = run_capture(["docker", "ps", "--filter", "name=^%s$" % name, "--filter", "status=running", "--format", "{{.Names}}"], timeout=15)
    if p is None or p.returncode != 0:
        return False
    return name in decode(p.stdout).split()


def compose_base(root, scaffold):
    return ["docker", "compose", "-p", "taybct-" + scaffold, "-f", str(root / "docker-compose.yml")]


def port_of(ports, key):
    value = (ports or {}).get(key)
    return value if value else DEFAULT_PUBLISHED_PORTS.get(key)


def ports_state_path(root):
    return root / STATE_DIR / PORTS_STATE_FILE


def load_ports_state(root):
    p = ports_state_path(root)
    if not p.is_file():
        return {}
    try:
        data = json.loads(p.read_text(encoding="utf-8"))
    except Exception:
        return {}
    raw = data.get("ports", data) if isinstance(data, dict) else {}
    result = {}
    if isinstance(raw, dict):
        for k, v in raw.items():
            if k not in DEFAULT_PUBLISHED_PORTS:
                continue
            try:
                port = int(v)
            except (TypeError, ValueError):
                continue
            if 1 <= port <= 65535:
                result[k] = port
    return result


def save_ports_state(root, ports):
    merged = load_ports_state(root)
    merged.update({k: int(v) for k, v in (ports or {}).items() if k in DEFAULT_PUBLISHED_PORTS})
    p = ports_state_path(root)
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps({
        "updatedAt": time.strftime("%Y-%m-%dT%H:%M:%S%z"),
        "ports": merged,
    }, ensure_ascii=False, indent=2), encoding="utf-8")


def active_ports(root):
    ports = dict(DEFAULT_PUBLISHED_PORTS)
    ports.update(load_ports_state(root))
    return ports


def container_host_port(name, container_port):
    p = run_capture(["docker", "port", name, "%d/tcp" % container_port], timeout=15)
    if p is None or p.returncode != 0:
        return None
    for line in decode(p.stdout).splitlines():
        m = re.search(r":(\d+)\s*$", line.strip())
        if m:
            return int(m.group(1))
    return None


def _port_free(port, used):
    return port not in used and not port_open(port)


def _find_free_port(start, used):
    port = start
    limit = min(start + 500, 65000)
    while port <= limit:
        if _port_free(port, used):
            return port
        port += 1
    return None


def resolve_service_ports(root, scaffold, requested):
    """确定中间件宿主机端口：空闲用默认端口，默认被占用时自动改用空闲端口并记录到 .taybct/ports.json。

    返回 (resolved, remaps, running_map)：
    - resolved: {映射键: 宿主机端口}
    - remaps: [(服务名, 映射键, 默认端口, 实际端口, 容器端口, 是否复用运行中容器), ...]
    - running_map: {服务名: 本脚手架的容器是否已在运行}
    """
    saved = load_ports_state(root)
    used = set()
    resolved = {}
    remaps = []
    running_map = {}
    for svc in requested:
        container = "taybct-%s-%s" % (scaffold, svc)
        running = container_running(container)
        running_map[svc] = running
        if running:
            for key, default_host, cport in SERVICE_PUBLISHED[svc]:
                host_port = container_host_port(container, cport) or saved.get(key) or default_host
                resolved[key] = host_port
                used.add(host_port)
                if host_port != default_host:
                    remaps.append((svc, key, default_host, host_port, cport, True))
            continue
        if svc == "nacos":
            # Nacos 客户端按 主端口+1000 访问 gRPC，必须成对选择空闲端口
            main = None
            for cand in (8848, saved.get("nacos")):
                if cand and _port_free(cand, used) and _port_free(cand + 1000, used):
                    main = cand
                    break
            if main is None:
                cand = 8849
                while cand <= 64000:
                    if _port_free(cand, used) and _port_free(cand + 1000, used):
                        main = cand
                        break
                    cand += 1
            if main is None:
                fail("无法为 nacos 找到可用宿主机端口（需要一对 p 与 p+1000 空闲端口）")
            console = None
            for cand in (8080, saved.get("nacos_console")):
                if cand and _port_free(cand, used):
                    console = cand
                    break
            if console is None:
                console = _find_free_port(8081, used)
            if console is None:
                fail("无法为 nacos 控制台找到可用宿主机端口（默认 8080 被占用）")
            resolved["nacos"] = main
            resolved["nacos_grpc"] = main + 1000
            resolved["nacos_console"] = console
            used.update((main, main + 1000, console))
            if main != 8848:
                remaps.append((svc, "nacos", 8848, main, 8848, False))
            if main + 1000 != 9848:
                remaps.append((svc, "nacos_grpc", 9848, main + 1000, 9848, False))
            if console != 8080:
                remaps.append((svc, "nacos_console", 8080, console, 8080, False))
            continue
        for key, default_host, cport in SERVICE_PUBLISHED[svc]:
            chosen = None
            for cand in (default_host, saved.get(key)):
                if cand and _port_free(cand, used):
                    chosen = cand
                    break
            if chosen is None:
                chosen = _find_free_port(default_host + 1, used)
            if chosen is None:
                fail("无法为 %s 找到可用宿主机端口（默认 %d 被占用）" % (svc, default_host))
            resolved[key] = chosen
            used.add(chosen)
            if chosen != default_host:
                remaps.append((svc, key, default_host, chosen, cport, False))
    return resolved, remaps, running_map


def ports_env(ports):
    env = {}
    for key, name in PORT_ENV_KEYS.items():
        if key in (ports or {}):
            env[name] = str(ports[key])
    return env


def remap_nacos_content(data_id, content, ports):
    """导入 Nacos 前按端口映射改写中间件配置（zip 文件保持脚手架默认，不改磁盘）。"""
    if data_id == "taybct-redis.yml":
        p = port_of(ports, "redis")
        return re.sub(r"(?m)^(\s*port:\s*)6379(\s*)$",
                      lambda m: m.group(1) + str(p) + m.group(2), content, count=1)
    if data_id == "taybct-mq.yml":
        p = port_of(ports, "rabbitmq")
        return re.sub(r"(?m)^(\s*port:\s*)5672(\s*)$",
                      lambda m: m.group(1) + str(p) + m.group(2), content, count=1)
    if data_id == "taybct-es.yml":
        return content.replace("http://127.0.0.1:9200", "http://127.0.0.1:%d" % port_of(ports, "elasticsearch"))
    if data_id == "taybct-file.yml":
        return content.replace("http://127.0.0.1:19000", "http://127.0.0.1:%d" % port_of(ports, "rustfs"))
    if data_id == "taybct-datasource.yml":
        return content.replace("127.0.0.1:5432", "127.0.0.1:%d" % port_of(ports, "postgres"))
    return content


def sync_single_datasource_port(root, pg_host_port):
    """single：把 application-datasource.yml 中本机 PostgreSQL 的 ENC URL 端口同步为映射端口。"""
    res_dir = key_resource_dir(root, "single")
    if res_dir is None:
        return False
    ds_file = res_dir / "application-datasource.yml"
    key_file = res_dir / "sm4.key"
    if not ds_file.is_file() or not key_file.is_file():
        return False
    sm4_key = key_file.read_bytes()
    if len(sm4_key) != 16:
        return False
    raw = ds_file.read_bytes().decode("utf-8")
    changed = [0]

    def repl(m):
        try:
            plain = sm4_decrypt_b64(m.group(1), sm4_key)
        except Exception:
            return m.group(0)
        new_plain, n = re.subn(r"^(jdbc:postgresql://(?:127\.0\.0\.1|localhost)):\d+",
                               lambda mm: mm.group(1) + ":%d" % pg_host_port, plain, count=1)
        if n and new_plain != plain:
            changed[0] += 1
            return "ENC(" + sm4_encrypt_b64(new_plain, sm4_key) + ")"
        return m.group(0)

    new_raw = _ENC_RE.sub(repl, raw)
    if changed[0]:
        ds_file.write_bytes(new_raw.encode("utf-8"))
        log("已将 %s 中 PostgreSQL 连接端口更新为 %d（ENC 重新加密）"
            % (ds_file.relative_to(root).as_posix(), pg_host_port))
        return True
    return False


# ---------------------------------------------------------------------------
# 镜像：本地复用 / 多源拉取回退 / 离线 tar 导入导出
# ---------------------------------------------------------------------------

DEFAULT_PULL_TIMEOUT = 300


def compose_service_images(root, services):
    """从 docker-compose.yml 解析 服务名 -> image 的映射。"""
    text = (root / "docker-compose.yml").read_text(encoding="utf-8", errors="ignore")
    images = {}
    current = None
    for line in text.splitlines():
        sm = re.match(r"^  ([A-Za-z0-9_-]+):\s*$", line)
        if sm:
            current = sm.group(1)
            continue
        if current:
            im = re.match(r'^\s+image:\s*"?([^"\s]+)"?\s*$', line)
            if im:
                images[current] = im.group(1)
    return {s: images[s] for s in services if s in images}


def resolve_services(scaffold, with_extras):
    """解析脚手架必需服务 + --with 额外服务，返回 (services, compose profiles)。"""
    requested = SCAFFOLD_SERVICES[scaffold][:]
    profiles = []

    def add(svc, profile):
        if svc not in requested:
            requested.append(svc)
        if profile not in profiles:
            profiles.append(profile)

    for extra in (with_extras or "").split(","):
        extra = extra.strip().lower()
        if not extra:
            continue
        if extra in ("mq", "rabbitmq"):
            add("rabbitmq", "mq")
        elif extra in ("es", "elasticsearch"):
            add("elasticsearch", "es")
        elif extra in ("logstash", "elk"):
            add("elasticsearch", "es")
            add("logstash", "logstash")
        elif extra in ("rustfs", "s3"):
            add("rustfs", "rustfs")
        else:
            fail("未知的 --with 选项: %s（可用: mq, es, logstash/elk, rustfs）" % extra)
    return requested, profiles


def image_exists(image):
    p = run_capture(["docker", "image", "inspect", image], timeout=20)
    return p is not None and p.returncode == 0


def split_image_name(image):
    """拆分镜像名为 (仓库路径, tag/digest 后缀)。"""
    slash = image.rfind("/")
    idx = max(image.rfind(":"), image.rfind("@"))
    if idx > slash:
        return image[:idx], image[idx:]
    return image, ""


def registry_refs(image, registry_arg=None):
    """生成候选拉取引用 [(ref, label), ...]。

    顺序：显式 --registry -> 环境变量 TAYBCT_IMAGE_REGISTRY（可逗号分隔多个） ->
    镜像原名（走 Docker 已配置的镜像加速/官方源） -> registry-1.docker.io 直连（绕开失效的 mirror）。
    """
    hosts = []
    if registry_arg:
        hosts.append(registry_arg)
    for h in os.environ.get("TAYBCT_IMAGE_REGISTRY", "").split(","):
        h = h.strip()
        if h:
            hosts.append(h)
    name, suffix = split_image_name(image)
    first = name.split("/", 1)[0]
    has_registry = "/" in name and ("." in first or ":" in first or first == "localhost")
    refs = []
    seen = set()
    for host in hosts:
        host = re.sub(r"^https?://", "", host.strip()).rstrip("/")
        if not host:
            continue
        if has_registry:
            path = name.split("/", 1)[1]
        elif "/" in name:
            path = name
        else:
            path = "library/" + name
        ref = host + "/" + path + suffix
        if ref not in seen:
            seen.add(ref)
            refs.append((ref, "指定镜像源 " + host))
    if image not in seen:
        seen.add(image)
        refs.append((image, "默认（Docker 已配置的镜像加速/官方源）"))
    if "/" not in name:
        direct = "registry-1.docker.io/library/" + name + suffix
    elif not has_registry:
        direct = "registry-1.docker.io/" + name + suffix
    else:
        direct = None
    if direct and direct not in seen:
        refs.append((direct, "Docker Hub 直连（绕开镜像加速）"))
    return refs


def pull_ref(ref, timeout):
    p = run_capture(["docker", "pull", ref], timeout=timeout)
    if p is None:
        return False, "docker 不可用"
    if p.returncode == 0:
        return True, ""
    if p.returncode == 124:
        return False, "超时（%d 秒）" % timeout
    lines = [l.strip() for l in (decode(p.stderr) + "\n" + decode(p.stdout)).splitlines() if l.strip()]
    return False, (lines[-1] if lines else "exit=%d" % p.returncode)[:180]


def ensure_image(image, registry_arg=None, timeout=DEFAULT_PULL_TIMEOUT, allow_pull=True):
    """确保标准镜像名可用：本地已有直接复用；否则多源依次拉取并 docker tag 为标准名。"""
    if image_exists(image):
        log("镜像已在本地: %s" % image)
        return True, ""
    if not allow_pull:
        return False, "本地缺少镜像（--no-pull 禁止联网拉取）"
    refs = registry_refs(image, registry_arg)
    last_err = ""
    for idx, (ref, label) in enumerate(refs, 1):
        log("拉取镜像 %s（%d/%d：%s）..." % (ref, idx, len(refs), label))
        ok, err = pull_ref(ref, timeout)
        if not ok:
            last_err = err
            log("  该源失败：%s" % err)
            continue
        if ref != image:
            p = run_capture(["docker", "tag", ref, image], timeout=30)
            if p is None or p.returncode != 0:
                last_err = "打标失败: %s" % (decode(p.stderr).strip()[:160] if p else "docker 不可用")
                log("  " + last_err)
                continue
        log("镜像就绪: %s" % image)
        return True, ""
    return False, last_err or "未知错误"


def ensure_service_images(root, services, registry_arg=None, timeout=DEFAULT_PULL_TIMEOUT, allow_pull=True):
    images = compose_service_images(root, services)
    failed = []
    for svc in services:
        image = images.get(svc)
        if not image:
            continue
        ok, err = ensure_image(image, registry_arg=registry_arg, timeout=timeout, allow_pull=allow_pull)
        if not ok:
            failed.append("%s（镜像 %s：%s）" % (svc, image, err))
    if failed:
        fail("镜像未就绪，无法启动容器：%s\n"
             "可尝试以下方式：\n"
             "  1) 指定镜像源重试：python taybct.py init --registry <加速域名或私有仓库>"
             "（也可设置环境变量 TAYBCT_IMAGE_REGISTRY，逗号分隔多个）\n"
             "  2) 在 Docker Desktop 中配置镜像加速（registry-mirrors）后重试\n"
             "  3) 离线导入：在可联网机器执行 python taybct.py images save，把 .taybct/images/*.tar 拷到本机后执行\n"
             "     python taybct.py images load && python taybct.py init --no-pull" % "；".join(failed))


# ---------------------------------------------------------------------------
# 选装中间件辅助：Logstash JDBC 驱动 / Elasticsearch 索引模板
# ---------------------------------------------------------------------------

JDBC_DRIVERS = (
    ("postgresql-42.7.8.jar", "org/postgresql/postgresql/42.7.8/postgresql-42.7.8.jar"),
    ("sqlite-jdbc-3.49.1.0.jar", "org/xerial/sqlite-jdbc/3.49.1.0/sqlite-jdbc-3.49.1.0.jar"),
)

# RabbitMQ 延迟消息插件（x-delayed-message）：官方 rabbitmq:3.13-management 镜像未内置，由 init 下载并安装
RABBITMQ_PLUGIN_NAME = "rabbitmq_delayed_message_exchange"
RABBITMQ_PLUGIN_VERSION = "3.13.0"
RABBITMQ_PLUGIN_FILE = "%s-%s.ez" % (RABBITMQ_PLUGIN_NAME, RABBITMQ_PLUGIN_VERSION)
RABBITMQ_PLUGIN_URL = (
    "https://github.com/rabbitmq/rabbitmq-delayed-message-exchange/releases/download/v%s/%s"
    % (RABBITMQ_PLUGIN_VERSION, RABBITMQ_PLUGIN_FILE)
)
MAVEN_REPOS = (
    "https://repo1.maven.org/maven2",
    "https://maven.aliyun.com/repository/public",
    "https://repo.huaweicloud.com/repository/maven",
)


def download_file(urls, dest, timeout=30):
    """依次尝试多个 URL 下载文件（每个 URL 先走系统代理、失败再直连）。"""
    last = ""
    for url in urls:
        for direct in (False, True):
            try:
                handlers = [urllib.request.ProxyHandler({})] if direct else []
                opener = urllib.request.build_opener(*handlers)
                req = urllib.request.Request(url, headers={"User-Agent": "taybct-cli/1.0"})
                with opener.open(req, timeout=timeout) as resp:
                    data = resp.read()
                if not data:
                    last = "空响应"
                    continue
                dest.parent.mkdir(parents=True, exist_ok=True)
                part = dest.with_name(dest.name + ".part")
                part.write_bytes(data)
                part.replace(dest)
                return True, ""
            except Exception as e:  # noqa: BLE001
                last = str(e)[:160]
    return False, last


def ensure_logstash_drivers(root, allow_download=True):
    """确保 Logstash JDBC 驱动 jar 存在于 .taybct/jdbc/（不入库、不随模板分发）。"""
    jdbc_dir = root / STATE_DIR / "jdbc"
    jdbc_dir.mkdir(parents=True, exist_ok=True)
    mirrors = [m.strip().rstrip("/") for m in os.environ.get("TAYBCT_MAVEN_MIRROR", "").split(",") if m.strip()]
    repos = mirrors + list(MAVEN_REPOS)
    errors = []
    for name, rel in JDBC_DRIVERS:
        target = jdbc_dir / name
        if target.is_file() and target.stat().st_size > 1024:
            continue
        if not allow_download:
            errors.append("%s（--no-pull 不联网下载）" % name)
            continue
        log("下载 Logstash JDBC 驱动 %s ..." % name)
        ok, err = download_file([r + "/" + rel for r in repos], target)
        if ok:
            log("  已保存: %s（%.1f MB）" % (target, target.stat().st_size / 1048576.0))
        else:
            errors.append("%s（%s）" % (name, err))
    if errors:
        fail("Logstash JDBC 驱动未就绪：%s\n"
             "可设置环境变量 TAYBCT_MAVEN_MIRROR 指向可用的 Maven 仓库（如 https://maven.aliyun.com/repository/public），\n"
             "或手动下载后放到 %s 再重试" % ("；".join(errors), jdbc_dir))


def _rabbitmq_plugin_running(container):
    """插件处于 [E*]（已启用且正在运行）状态才算可用；[E ] 仅写入 enabled_plugins 尚未加载。"""
    p = run_capture(["docker", "exec", container, "rabbitmq-plugins", "list"], timeout=30)
    if p is None or p.returncode != 0:
        return False
    pattern = r"\[E\*\]\s+" + re.escape(RABBITMQ_PLUGIN_NAME)
    return re.search(pattern, decode(p.stdout)) is not None


def ensure_rabbitmq_delayed_plugin(root, scaffold, allow_download=True):
    """在 RabbitMQ 容器内安装并启用延迟消息插件（x-delayed-message），供应用声明延迟交换机。"""
    container = "taybct-%s-rabbitmq" % scaffold
    if not container_running(container):
        fail("RabbitMQ 容器未运行，无法安装延迟消息插件（%s）" % container)

    # 已启用且运行中则直接返回（重复 init 幂等）
    if _rabbitmq_plugin_running(container):
        log("RabbitMQ 延迟消息插件已启用: %s" % RABBITMQ_PLUGIN_NAME)
        return True

    cache_dir = root / STATE_DIR / "rabbitmq"
    local = cache_dir / RABBITMQ_PLUGIN_FILE
    if not (local.is_file() and local.stat().st_size > 1024):
        if not allow_download:
            fail("缺少 RabbitMQ 延迟消息插件 %s（--no-pull 不联网下载）\n"
                 "请手动下载 %s 放到 %s 后重试，或去掉 --no-pull" % (RABBITMQ_PLUGIN_FILE, RABBITMQ_PLUGIN_URL, local))
        log("下载 RabbitMQ 延迟消息插件 %s ..." % RABBITMQ_PLUGIN_FILE)
        urls = [u.strip() for u in os.environ.get("TAYBCT_RABBITMQ_PLUGIN_URL", "").split(",") if u.strip()]
        urls.append(RABBITMQ_PLUGIN_URL)
        ok, err = download_file(urls, local)
        if not ok:
            fail("下载 RabbitMQ 延迟消息插件失败（%s）\n"
                 "可设置环境变量 TAYBCT_RABBITMQ_PLUGIN_URL（多个地址用逗号分隔）指向可访问的地址，\n"
                 "或手动下载 %s 放到 %s 后重新执行 python taybct.py init" % (err, RABBITMQ_PLUGIN_URL, local))
        log("  已保存: %s（%.1f KB）" % (local, local.stat().st_size / 1024.0))

    # 拷贝到容器插件目录（/plugins 指向 /opt/rabbitmq/plugins；容器内已有则跳过）
    p = run_capture(["docker", "exec", container, "test", "-f",
                     "/opt/rabbitmq/plugins/" + RABBITMQ_PLUGIN_FILE], timeout=15)
    if p is None or p.returncode != 0:
        p = run_capture(["docker", "cp", str(local),
                         container + ":/opt/rabbitmq/plugins/" + RABBITMQ_PLUGIN_FILE], timeout=60)
        if p is None or p.returncode != 0:
            fail("复制 RabbitMQ 延迟消息插件到容器失败: %s" % (
                decode(p.stderr).strip() if p else "docker 不可用"))

    # 必须等待节点可交互后在线启用：节点未完全就绪时 enable 可能只写配置不加载（[E ]），
    # 因此循环执行 --online enable 并校验插件进入 [E*] 运行状态。
    last_err = ""
    deadline = time.time() + 90
    while time.time() < deadline:
        p = run_capture(["docker", "exec", container, "rabbitmq-plugins", "enable", "--online",
                         RABBITMQ_PLUGIN_NAME], timeout=60)
        if p is not None and p.returncode != 0:
            last_err = decode(p.stderr)[-300:].strip() or decode(p.stdout)[-300:].strip()
        if _rabbitmq_plugin_running(container):
            log("已安装并启用 RabbitMQ 延迟消息插件: %s（容器重启后保留；容器重建后重新执行 init 会自动补装）"
                % RABBITMQ_PLUGIN_NAME)
            return True
        time.sleep(2)
    fail("启用 RabbitMQ 延迟消息插件失败（插件未进入运行状态）: %s" % (last_err or "请查看 docker logs %s" % container))


def http_put_json(url, raw, timeout=15):
    data = raw if isinstance(raw, bytes) else json.dumps(raw).encode("utf-8")
    req = urllib.request.Request(url, data=data, method="PUT", headers={"Content-Type": "application/json"})
    try:
        with urllib.request.urlopen(req, timeout=timeout) as resp:
            return resp.status, resp.read().decode("utf-8", errors="replace")
    except urllib.error.HTTPError as e:
        try:
            body = e.read().decode("utf-8", errors="replace")
        except Exception:
            body = ""
        return e.code, body
    except Exception as e:  # noqa: BLE001
        return 0, str(e)


def apply_es_index_template(root, ports=None):
    """把 _ini/logstash/taybct_api_log.json 索引模板 PUT 到本地 Elasticsearch（对应 ESApiLog 索引）。"""
    tpl = root / "_ini" / "logstash" / "taybct_api_log.json"
    if not tpl.is_file():
        return False, "缺少索引模板 %s" % tpl
    es_port = port_of(ports, "elasticsearch")
    code, body = http_put_json("http://127.0.0.1:%d/_index_template/taybct_api_log" % es_port, tpl.read_bytes())
    if code in (200, 201):
        log("Elasticsearch 索引模板已应用: taybct_api_log（_ini/logstash/taybct_api_log.json）")
        return True, ""
    return False, "HTTP %s %s" % (code, body[:200])


# ---------------------------------------------------------------------------
# init
# ---------------------------------------------------------------------------

def wait_service(svc, timeout, ports=None, scaffold=None):
    deadline = time.time() + timeout
    nacos_port = port_of(ports, "nacos")
    nacos_base = "http://127.0.0.1:%d/nacos" % nacos_port
    while time.time() < deadline:
        if svc == "nacos":
            code, _ = http_request(nacos_base + "/v3/admin/core/state/liveness", timeout=2)
            if code == 200:
                return True
            code, body = http_request(nacos_base + "/v3/auth/user/login",
                                      form={"username": "nacos", "password": "nacos"}, timeout=3)
            if code == 200 and "accessToken" in body:
                return True
        elif svc == "redis":
            if redis_ping(port_of(ports, "redis")):
                return True
        elif svc == "rabbitmq":
            mq_port = port_of(ports, "rabbitmq")
            if port_open(mq_port):
                container = "taybct-%s-rabbitmq" % scaffold if scaffold else ""
                if container and container_running(container):
                    p = run_capture(["docker", "exec", container, "rabbitmq-diagnostics", "-q", "ping"], timeout=15)
                    if p is not None and p.returncode == 0:
                        return True
                else:
                    time.sleep(1.5)
                    return port_open(mq_port)
        elif svc == "postgres":
            pg_port = port_of(ports, "postgres")
            if port_open(pg_port):
                # 首次启动时 Docker 端口代理先监听、初始化 SQL 仍在执行；用容器内 TCP 查询确认真正就绪
                container = "taybct-%s-postgres" % scaffold if scaffold else ""
                if container and container_running(container):
                    p = run_capture([
                        "docker", "exec", "-e", "PGPASSWORD=" + PG_PASSWORD, container,
                        "psql", "-h", "127.0.0.1", "-p", "5432", "-U", PG_USER, "-d", "postgres",
                        "-At", "-c", "SELECT 1",
                    ], timeout=15)
                    if p is not None and p.returncode == 0 and "1" in decode(p.stdout):
                        return True
                else:
                    time.sleep(1.5)
                    return port_open(pg_port)
        elif svc == "elasticsearch":
            code, body = http_request("http://127.0.0.1:%d/_cluster/health" % port_of(ports, "elasticsearch"), timeout=3)
            if code == 200:
                data = parse_json(body) or {}
                if data.get("status") in ("green", "yellow"):
                    return True
        elif svc == "logstash":
            if port_open(port_of(ports, "logstash")):
                return True
        elif svc == "rustfs":
            code, _ = http_request("http://127.0.0.1:%d/health" % port_of(ports, "rustfs"), timeout=3)
            if code == 200:
                return True
        else:
            port = port_of(ports, svc)
            if port and port_open(port):
                return True
        time.sleep(2)
    return False


def parse_json(body):
    try:
        data = json.loads(body)
    except Exception:
        return None
    return data if isinstance(data, dict) else None


def api_ok(body):
    """Nacos v3 统一返回体：{"code":0,"data":true,...}；无法解析时退回字符串判断。"""
    data = parse_json(body)
    if data is None:
        return "true" in body.lower() and "false" not in body.lower()
    value = data.get("data")
    if value is True:
        return True
    if isinstance(value, str):
        return value.strip().lower() == "true"
    if value is not None:
        return bool(value)
    code = data.get("code")
    return code in (0, "0", 200, "200") and "error" not in body.lower()


def nacos_ensure_admin(base=None):
    """Nacos 2.4+ 不再内置管理员密码：首次开启鉴权后调用 /v3/auth/user/admin 初始化 nacos/nacos。"""
    code, body = http_request((base or NACOS_BASE) + "/v3/auth/user/admin", form={"password": "nacos"})
    return code == 200 and api_ok(body)


def nacos_token(base=None):
    """Nacos 3.x：POST /v3/auth/user/login 获取 accessToken；服务端关闭鉴权时返回 None。"""
    code, body = http_request((base or NACOS_BASE) + "/v3/auth/user/login",
                              form={"username": "nacos", "password": "nacos"})
    if code == 200:
        data = parse_json(body) or {}
        token = data.get("accessToken") or data.get("access_token")
        if token:
            return token
    return None


def nacos_login(base=None):
    """登录 Nacos；全新实例尚未初始化管理员时自动初始化 nacos/nacos 后重试。"""
    token = nacos_token(base)
    if token is not None:
        return token
    if nacos_ensure_admin(base):
        log("已初始化 Nacos 管理员用户 nacos（密码 nacos）")
        return nacos_token(base)
    return None


def nacos_ensure_namespace(token, base=None):
    base = base or NACOS_BASE
    q = {"namespaceId": NACOS_NAMESPACE}
    if token:
        q["accessToken"] = token
    check_url = base + "/v3/admin/core/namespace/check?" + urllib.parse.urlencode(q)
    code, body = http_request(check_url)
    if code == 200 and api_ok(body):
        return True

    form = {
        "namespaceId": NACOS_NAMESPACE,
        "namespaceName": NACOS_NAMESPACE,
        "namespaceDesc": "Spring TayBct local dev namespace",
    }
    if token:
        form["accessToken"] = token
    code, body = http_request(base + "/v3/admin/core/namespace", form=form)
    if code == 200 and api_ok(body):
        return True
    # 并发/已存在时再次确认
    code2, body2 = http_request(check_url)
    return code2 == 200 and api_ok(body2)


def import_nacos_configs(root, ports=None):
    zip_path = root / "_ini" / "nacos" / "nacos-config.zip"
    if not zip_path.is_file():
        fail("缺少 Nacos 初始化配置包: %s" % zip_path)
    nacos_port = port_of(ports, "nacos")
    base = "http://127.0.0.1:%d/nacos" % nacos_port
    token = nacos_login(base)
    if not nacos_ensure_namespace(token, base):
        fail("创建 Nacos 命名空间 %s 失败（请确认 Nacos 已启动且 nacos/nacos 可登录: http://127.0.0.1:%d/nacos）" % (NACOS_NAMESPACE, nacos_port))

    items = []
    with zipfile.ZipFile(zip_path) as z:
        for name in z.namelist():
            if name.endswith("/") or name.endswith(".metadata.yml"):
                continue
            parts = name.split("/")
            if len(parts) < 2:
                continue
            group = parts[0] or NACOS_GROUP
            data_id = parts[-1]
            content = remap_nacos_content(data_id, z.read(name).decode("utf-8"), ports)
            ctype = "json" if data_id.endswith(".json") else "yaml"
            items.append((group, data_id, content, ctype))

    ok = 0
    errors = []
    for group, data_id, content, ctype in items:
        form = {
            "dataId": data_id,
            "groupName": group,
            "namespaceId": NACOS_NAMESPACE,
            "content": content,
            "type": ctype,
        }
        if token:
            form["accessToken"] = token
        code, body = http_request(base + "/v3/admin/cs/config", form=form, timeout=20)
        if code == 200 and api_ok(body):
            ok += 1
        else:
            errors.append("%s/%s: HTTP %s %s" % (group, data_id, code, body[:120].strip()))

    if ok == 0:
        fail("导入 Nacos 配置失败（0/%d）：%s%s" % (
            len(items), "; ".join(errors[:3]),
            "（请确认 Nacos 已开启鉴权并可用 nacos/nacos 登录）" if token is None else ""))

    # 抽检一条配置
    q = {"dataId": "taybct.yml", "groupName": NACOS_GROUP, "namespaceId": NACOS_NAMESPACE}
    if token:
        q["accessToken"] = token
    code, body = http_request(base + "/v3/admin/cs/config?" + urllib.parse.urlencode(q))
    verify_ok = code == 200 and "application:" in body
    log("Nacos 配置导入：%d/%d 成功，命名空间 %s，分组 %s%s" % (
        ok, len(items), NACOS_NAMESPACE, NACOS_GROUP, "" if verify_ok else "（抽检 taybct.yml 未命中，请检查）"))
    if errors:
        for e in errors[:5]:
            print("        未成功: " + e, file=sys.stderr)
    if not verify_ok or errors:
        return False
    return True


def pg_psql(root, scaffold, sql=None, stdin_bytes=None, database="postgres", ports=None):
    """在 PostgreSQL 中执行 SQL：优先复用运行中的 compose 容器，否则用一次性 postgres 容器连接。"""
    container = "taybct-%s-postgres" % scaffold
    if container_running(container):
        base = ["docker", "exec", "-i", container, "psql", "-U", PG_USER, "-d", database, "-v", "ON_ERROR_STOP=1"]
    else:
        base = [
            "docker", "run", "--rm", "-i",
            "--add-host", "host.docker.internal:host-gateway",
            "-e", "PGPASSWORD=" + PG_PASSWORD,
            "postgres:15",
            "psql", "-h", "host.docker.internal", "-p", str(port_of(ports, "postgres")), "-U", PG_USER, "-d", database,
            "-v", "ON_ERROR_STOP=1",
        ]
    if stdin_bytes is not None:
        cmd = base + ["-f", "-", "-q"]
        p = run_capture(cmd, cwd=root, input_bytes=stdin_bytes, timeout=180)
    else:
        cmd = base + ["-At", "-c", sql]
        p = run_capture(cmd, cwd=root, timeout=60)
    if p is None:
        return 127, "", "docker 不可用"
    return p.returncode, decode(p.stdout), decode(p.stderr)


def init_database(root, scaffold, rotated_hash=None, ports=None):
    if scaffold == "cloud":
        sqlite_path = root / "_ini" / "sqlite" / "taybct.db"
        if sqlite_path.is_file():
            log("cloud 默认数据源为 SQLite: %s（已随脚手架提供）" % sqlite_path)
        else:
            log("警告: 未找到 %s，cloud 默认数据源可能无法启动" % sqlite_path)

    required = scaffold == "single"
    pg_port = port_of(ports, "postgres")
    if not port_open(pg_port):
        msg = "PostgreSQL %d 不可达，跳过数据库初始化" % pg_port
        if required:
            fail(msg + "（single 默认数据源为 PostgreSQL，请先执行 taybct.py init 启动 postgres）")
        log("警告: " + msg)
        return
    rc, out, err = pg_psql(root, scaffold, "SELECT 1 FROM pg_database WHERE datname='%s'" % PG_DB, ports=ports)
    if rc != 0:
        msg = "连接 PostgreSQL 失败: %s" % (err.strip() or out.strip())
        if required:
            fail(msg)
        log("警告: " + msg + "，跳过 PostgreSQL 初始化（cloud 默认使用 SQLite）")
        return
    if "1" not in out.split():
        rc, out, err = pg_psql(root, scaffold, 'CREATE DATABASE "%s"' % PG_DB, ports=ports)
        if rc != 0:
            msg = "创建数据库 %s 失败: %s" % (PG_DB, err.strip() or out.strip())
            if required:
                fail(msg)
            log("警告: " + msg)
            return
        log("已创建数据库 %s" % PG_DB)

    rc, out, err = pg_psql(root, scaffold, "SELECT to_regclass('public.api_log') IS NOT NULL", database=PG_DB, ports=ports)
    if rc != 0:
        msg = "检查 PostgreSQL 表结构失败: %s" % (err.strip() or out.strip())
        if required:
            fail(msg)
        log("警告: " + msg)
        return
    if out.strip().lower() == "t":
        log("PostgreSQL 数据库 %s 已初始化（存在 public.api_log），跳过导入" % PG_DB)
    else:
        sql_file = root / "_ini" / "pgsql" / "taybct.sql"
        if not sql_file.is_file():
            fail("缺少数据库初始化脚本: %s" % sql_file)
        log("导入数据库脚本 _ini/pgsql/taybct.sql ...")
        rc, out, err = pg_psql(root, scaffold, stdin_bytes=sql_file.read_bytes(), database=PG_DB, ports=ports)
        if rc != 0:
            msg = "导入 _ini/pgsql/taybct.sql 失败: %s" % (err.strip()[:500] or out.strip()[:500])
            if required:
                fail(msg)
            log("警告: " + msg)
            return
        log("数据库 %s 表结构导入完成" % PG_DB)

    extra = root / "_ini" / "pgsql" / "scheduled_log_centralized.sql"
    if extra.is_file():
        rc, out, err = pg_psql(root, scaffold, "SELECT to_regclass('public.scheduled_log_centralized') IS NOT NULL", database=PG_DB, ports=ports)
        if rc == 0 and out.strip().lower() != "t":
            log("导入数据库脚本 _ini/pgsql/scheduled_log_centralized.sql ...")
            rc, out, err = pg_psql(root, scaffold, stdin_bytes=extra.read_bytes(), database=PG_DB, ports=ports)
            if rc != 0:
                log("警告: 导入 scheduled_log_centralized.sql 失败: %s" % (err.strip()[:300] or out.strip()[:300]))
            else:
                log("数据库 %s 定时任务日志表导入完成" % PG_DB)

    if rotated_hash:
        update_pg_sys_user_password(root, scaffold, rotated_hash, ports=ports)


# ---------------------------------------------------------------------------
# 证书 / 密钥轮换（RSA / SM2 / JWT 密钥库 + SM3 / SM4 密钥）
# ---------------------------------------------------------------------------

# SM4 标准 S 盒 / FK / CK（用于重新加密配置中的 ENC(...) 文本，SM4/ECB/PKCS5Padding）
_SM4_SBOX = (
    0xd6, 0x90, 0xe9, 0xfe, 0xcc, 0xe1, 0x3d, 0xb7, 0x16, 0xb6, 0x14, 0xc2, 0x28, 0xfb, 0x2c, 0x05,
    0x2b, 0x67, 0x9a, 0x76, 0x2a, 0xbe, 0x04, 0xc3, 0xaa, 0x44, 0x13, 0x26, 0x49, 0x86, 0x06, 0x99,
    0x9c, 0x42, 0x50, 0xf4, 0x91, 0xef, 0x98, 0x7a, 0x33, 0x54, 0x0b, 0x43, 0xed, 0xcf, 0xac, 0x62,
    0xe4, 0xb3, 0x1c, 0xa9, 0xc9, 0x08, 0xe8, 0x95, 0x80, 0xdf, 0x94, 0xfa, 0x75, 0x8f, 0x3f, 0xa6,
    0x47, 0x07, 0xa7, 0xfc, 0xf3, 0x73, 0x17, 0xba, 0x83, 0x59, 0x3c, 0x19, 0xe6, 0x85, 0x4f, 0xa8,
    0x68, 0x6b, 0x81, 0xb2, 0x71, 0x64, 0xda, 0x8b, 0xf8, 0xeb, 0x0f, 0x4b, 0x70, 0x56, 0x9d, 0x35,
    0x1e, 0x24, 0x0e, 0x5e, 0x63, 0x58, 0xd1, 0xa2, 0x25, 0x22, 0x7c, 0x3b, 0x01, 0x21, 0x78, 0x87,
    0xd4, 0x00, 0x46, 0x57, 0x9f, 0xd3, 0x27, 0x52, 0x4c, 0x36, 0x02, 0xe7, 0xa0, 0xc4, 0xc8, 0x9e,
    0xea, 0xbf, 0x8a, 0xd2, 0x40, 0xc7, 0x38, 0xb5, 0xa3, 0xf7, 0xf2, 0xce, 0xf9, 0x61, 0x15, 0xa1,
    0xe0, 0xae, 0x5d, 0xa4, 0x9b, 0x34, 0x1a, 0x55, 0xad, 0x93, 0x32, 0x30, 0xf5, 0x8c, 0xb1, 0xe3,
    0x1d, 0xf6, 0xe2, 0x2e, 0x82, 0x66, 0xca, 0x60, 0xc0, 0x29, 0x23, 0xab, 0x0d, 0x53, 0x4e, 0x6f,
    0xd5, 0xdb, 0x37, 0x45, 0xde, 0xfd, 0x8e, 0x2f, 0x03, 0xff, 0x6a, 0x72, 0x6d, 0x6c, 0x5b, 0x51,
    0x8d, 0x1b, 0xaf, 0x92, 0xbb, 0xdd, 0xbc, 0x7f, 0x11, 0xd9, 0x5c, 0x41, 0x1f, 0x10, 0x5a, 0xd8,
    0x0a, 0xc1, 0x31, 0x88, 0xa5, 0xcd, 0x7b, 0xbd, 0x2d, 0x74, 0xd0, 0x12, 0xb8, 0xe5, 0xb4, 0xb0,
    0x89, 0x69, 0x97, 0x4a, 0x0c, 0x96, 0x77, 0x7e, 0x65, 0xb9, 0xf1, 0x09, 0xc5, 0x6e, 0xc6, 0x84,
    0x18, 0xf0, 0x7d, 0xec, 0x3a, 0xdc, 0x4d, 0x20, 0x79, 0xee, 0x5f, 0x3e, 0xd7, 0xcb, 0x39, 0x48,
)
_SM4_FK = (0xa3b1bac6, 0x56aa3350, 0x677d9197, 0xb27022dc)
_SM4_CK = (
    0x00070e15, 0x1c232a31, 0x383f464d, 0x545b6269, 0x70777e85, 0x8c939aa1, 0xa8afb6bd, 0xc4cbd2d9,
    0xe0e7eef5, 0xfc030a11, 0x181f262d, 0x343b4249, 0x50575e65, 0x6c737a81, 0x888f969d, 0xa4abb2b9,
    0xc0c7ced5, 0xdce3eaf1, 0xf8ff060d, 0x141b2229, 0x30373e45, 0x4c535a61, 0x686f767d, 0x848b9299,
    0xa0a7aeb5, 0xbcc3cad1, 0xd8dfe6ed, 0xf4fb0209, 0x10171e25, 0x2c333a41, 0x484f565d, 0x646b7279,
)


def _sm4_rotl(x, n):
    return ((x << n) | (x >> (32 - n))) & 0xFFFFFFFF


def _sm4_tau(a):
    b = _SM4_SBOX
    return (b[(a >> 24) & 0xFF] << 24) | (b[(a >> 16) & 0xFF] << 16) | (b[(a >> 8) & 0xFF] << 8) | b[a & 0xFF]


def _sm4_t(a, decrypt=False):
    b = _sm4_tau(a)
    if decrypt:
        return b ^ _sm4_rotl(b, 13) ^ _sm4_rotl(b, 23)
    return b ^ _sm4_rotl(b, 2) ^ _sm4_rotl(b, 10) ^ _sm4_rotl(b, 18) ^ _sm4_rotl(b, 24)


def _sm4_round_keys(key):
    if len(key) != 16:
        raise ValueError("SM4 密钥必须是 16 字节")
    k = [struct.unpack(">I", key[i * 4:i * 4 + 4])[0] ^ _SM4_FK[i] for i in range(4)]
    rk = []
    for i in range(32):
        ki = k[i] ^ _sm4_t(k[i + 1] ^ k[i + 2] ^ k[i + 3] ^ _SM4_CK[i], decrypt=True)
        k.append(ki)
        rk.append(ki)
    return rk


def _sm4_block(block, rk, decrypt=False):
    x = [struct.unpack(">I", block[i * 4:i * 4 + 4])[0] for i in range(4)]
    for i in range(32):
        r = rk[31 - i] if decrypt else rk[i]
        x.append(x[i] ^ _sm4_t(x[i + 1] ^ x[i + 2] ^ x[i + 3] ^ r))
    return struct.pack(">4I", x[35], x[34], x[33], x[32])


def sm4_encrypt_b64(text, key):
    rk = _sm4_round_keys(key)
    raw = text.encode("utf-8")
    pad = 16 - len(raw) % 16
    raw += bytes([pad]) * pad
    out = b"".join(_sm4_block(raw[i:i + 16], rk) for i in range(0, len(raw), 16))
    return base64.b64encode(out).decode("ascii")


def sm4_decrypt_b64(text, key):
    rk = _sm4_round_keys(key)
    raw = base64.b64decode(text)
    if not raw or len(raw) % 16 != 0:
        raise ValueError("密文长度不合法")
    out = b"".join(_sm4_block(raw[i:i + 16], rk, decrypt=True) for i in range(0, len(raw), 16))
    pad = out[-1]
    if pad < 1 or pad > 16 or out[-pad:] != bytes([pad]) * pad:
        raise ValueError("填充不合法")
    return out[:-pad].decode("utf-8")


def key_resource_dir(root, scaffold):
    if scaffold == "single":
        d = root / "run" / "src" / "main" / "resources"
        return d if d.is_dir() else None
    cands = sorted(root.glob("*-common/src/main/resources"))
    return cands[0] if cands else None


def sha256_file(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def load_key_manifest(root):
    p = root / KEY_MANIFEST
    if not p.is_file():
        return None
    try:
        data = json.loads(p.read_text(encoding="utf-8"))
        files = data.get("files")
        return files if isinstance(files, dict) else None
    except Exception:
        return None


def key_status(root, scaffold):
    res_dir = key_resource_dir(root, scaffold)
    manifest = load_key_manifest(root)
    info = {
        "dir": res_dir, "manifest": manifest,
        "missing": [], "bundled": [], "rotated": [], "unknown": [], "hashes": {},
    }
    if res_dir is None:
        info["missing"] = list(KEY_FILE_NAMES)
        info["needs_rotation"] = True
        return info
    for name in KEY_FILE_NAMES:
        f = res_dir / name
        if not f.is_file() or f.stat().st_size == 0:
            info["missing"].append(name)
            continue
        h = sha256_file(f)
        info["hashes"][name] = h
        expected = (manifest or {}).get(name)
        if not expected:
            info["unknown"].append(name)
        elif h == expected:
            info["bundled"].append(name)
        else:
            info["rotated"].append(name)
    info["needs_rotation"] = bool(info["missing"] or info["bundled"] or info["unknown"] or manifest is None)
    return info


_ENC_RE = re.compile(r"ENC\(([A-Za-z0-9+/=]+)\)")
_ENC_SCAN_SKIP_DIRS = {
    ".git", ".idea", ".gradle", "build", "target", "node_modules", "logs", ".taybct",
    "out", "temp", "files", "assets", "static",
}
_ENC_SCAN_EXTS = {".yml", ".yaml", ".properties"}


def _rewrite_enc_text(text, old_key, new_key):
    count = 0

    def repl(m):
        nonlocal count
        plain = sm4_decrypt_b64(m.group(1), old_key)
        count += 1
        return "ENC(" + sm4_encrypt_b64(plain, new_key) + ")"

    new_text = _ENC_RE.sub(repl, text)
    return new_text, count


def rewrite_enc_in_configs(root, old_sm4_key, new_sm4_key):
    changed = []
    total = 0
    for dirpath, dirnames, filenames in os.walk(root):
        dirnames[:] = [d for d in dirnames if d not in _ENC_SCAN_SKIP_DIRS]
        for fn in filenames:
            if Path(fn).suffix.lower() not in _ENC_SCAN_EXTS:
                continue
            p = Path(dirpath) / fn
            try:
                text = p.read_bytes().decode("utf-8")
            except Exception:
                continue
            if "ENC(" not in text:
                continue
            try:
                new_text, n = _rewrite_enc_text(text, old_sm4_key, new_sm4_key)
            except Exception as e:
                log("警告: 跳过 %s（%s）" % (p.relative_to(root), e))
                continue
            if n:
                p.write_bytes(new_text.encode("utf-8"))
                changed.append(str(p.relative_to(root)).replace("\\", "/"))
                total += n

    for zpath in sorted((root / "_ini" / "nacos").glob("*.zip")) if (root / "_ini" / "nacos").is_dir() else []:
        with zipfile.ZipFile(zpath) as zin:
            entries = []
            zcount = 0
            changed_entries = []
            for info in zin.infolist():
                data = zin.read(info.filename)
                if not info.is_dir() and Path(info.filename).suffix.lower() in _ENC_SCAN_EXTS:
                    try:
                        text = data.decode("utf-8")
                    except Exception:
                        text = None
                    if text is not None and "ENC(" in text:
                        try:
                            new_text, n = _rewrite_enc_text(text, old_sm4_key, new_sm4_key)
                        except Exception as e:
                            log("警告: 跳过 %s!%s（%s）" % (zpath.name, info.filename, e))
                            n = 0
                        if n:
                            data = new_text.encode("utf-8")
                            zcount += n
                            changed_entries.append(info.filename)
                entries.append((info, data))
        if zcount:
            tmp = zpath.with_name(zpath.name + ".tmp")
            with zipfile.ZipFile(tmp, "w", zipfile.ZIP_DEFLATED) as zout:
                for info, data in entries:
                    zout.writestr(info, data)
            os.replace(tmp, zpath)
            changed.append("%s（%s）" % (zpath.relative_to(root).as_posix(), ",".join(changed_entries)))
            total += zcount
    return changed, total


def _split_sql_values(body):
    fields = []
    buf = []
    in_str = False
    i = 0
    n = len(body)
    while i < n:
        c = body[i]
        if in_str:
            buf.append(c)
            if c == "'":
                if i + 1 < n and body[i + 1] == "'":
                    buf.append(body[i + 1])
                    i += 2
                    continue
                in_str = False
        else:
            if c == "'":
                in_str = True
                buf.append(c)
            elif c == ",":
                fields.append("".join(buf).strip())
                buf = []
            else:
                buf.append(c)
        i += 1
    if in_str:
        return None
    fields.append("".join(buf).strip())
    return fields


_SYS_USER_INSERT_RE = re.compile(
    r'^\s*INSERT\s+INTO\s+(?:"?public"?\.)?"?sys_user"?\s+VALUES\s*\(',
    re.IGNORECASE,
)


def rewrite_sql_sys_user_passwords(sql_text, new_hash):
    out = []
    changed = 0
    for line in sql_text.splitlines(keepends=True):
        m = _SYS_USER_INSERT_RE.match(line)
        if m:
            body_start = m.end() - 1
            end = line.rfind(");")
            if end > body_start:
                fields = _split_sql_values(line[body_start + 1:end])
                if fields and len(fields) >= 6:
                    fields[5] = "'" + new_hash.replace("'", "''") + "'"
                    out.append(line[:body_start + 1] + ", ".join(fields) + line[end:])
                    changed += 1
                    continue
        out.append(line)
    return "".join(out), changed


def update_sqlite_sys_user_password(db_path, new_hash):
    if not db_path.is_file():
        return None
    con = sqlite3.connect(str(db_path))
    try:
        cur = con.cursor()
        row = cur.execute("SELECT name FROM sqlite_master WHERE type='table' AND name='sys_user'").fetchone()
        if not row:
            return None
        cur.execute("UPDATE sys_user SET password = ?", (new_hash,))
        n = cur.rowcount
        con.commit()
        return n
    finally:
        con.close()


def update_pg_sys_user_password(root, scaffold, new_hash, ports=None):
    pg_port = port_of(ports, "postgres")
    if not port_open(pg_port):
        log("警告: PostgreSQL %d 不可达，跳过本地库 sys_user 密码更新（_ini/pgsql/taybct.sql 已更新）" % pg_port)
        return False
    try:
        rc, out, err = pg_psql(root, scaffold, "SELECT to_regclass('public.sys_user') IS NOT NULL", database=PG_DB, ports=ports)
        if rc != 0:
            log("警告: 检查 PostgreSQL sys_user 失败: %s" % (err.strip() or out.strip()))
            return False
        if out.strip().lower() != "t":
            return False
        sql = "UPDATE public.sys_user SET password = '%s'" % new_hash.replace("'", "''")
        rc, out, err = pg_psql(root, scaffold, sql, database=PG_DB, ports=ports)
        if rc != 0:
            log("警告: 更新 PostgreSQL sys_user 密码失败: %s" % (err.strip() or out.strip()))
            return False
        log("已将 PostgreSQL %s 库 sys_user 全部用户密码重置（SM3+SM4 密文已更新）" % PG_DB)
        return True
    except Exception as e:
        log("警告: 更新 PostgreSQL sys_user 密码失败: %s" % e)
        return False


def _key_gen_target(root, scaffold):
    if scaffold == "single":
        mod = root / "run"
    else:
        mods = sorted(root.glob("*-modules/*-module-system"))
        mod = mods[0] if mods else None
    if mod is None or not mod.is_dir():
        return None, None
    test_java = mod / "src" / "test" / "java"
    gen = None
    if test_java.is_dir():
        found = sorted(test_java.rglob("GenKeys.java"))
        gen = found[0] if found else None
    return mod, gen


def _sanitize_build_output(text):
    lines = []
    for line in text.splitlines():
        s = line.strip()
        if len(s) > 80 and re.fullmatch(r"[A-Za-z0-9+/=]+", s):
            lines.append("<base64 已省略>")
        else:
            lines.append(line)
    return "\n".join(lines[-40:])


def run_key_generator(root, scaffold, target_dir, result_file, default_password, validity_days, timeout=600):
    mod, gen = _key_gen_target(root, scaffold)
    if mod is None or gen is None:
        fail("未找到密钥生成器 GenKeys.java（应位于 *-module-system 或 run 的 src/test/java），无法轮换证书/密钥")
    env = dict(os.environ)
    env["TAYBCT_KEY_DIR"] = str(target_dir)
    env["TAYBCT_RESULT_FILE"] = str(result_file)
    env["TAYBCT_DEFAULT_PASSWORD"] = default_password
    env["TAYBCT_KEY_VALIDITY_DAYS"] = str(validity_days)
    rel_mod = str(mod.relative_to(root)).replace("\\", "/")
    mvn = shutil.which("mvn")
    if mvn:
        cmd = [
            mvn, "-q", "-B", "-ntp",
            "-pl", rel_mod, "-am", "test",
            "-DskipTests=false",
            "-Dtest=GenKeys#rotate",
            "-DfailIfNoTests=false",
            "-Dsurefire.failIfNoSpecifiedTests=false",
        ]
    else:
        gradlew = root / ("gradlew.bat" if os.name == "nt" else "gradlew")
        if not gradlew.is_file():
            fail("密钥轮换需要 Maven 或 Gradle Wrapper（未找到 mvn / gradlew）；如确需跳过请加 --keep-keys")
        cmd = [
            str(gradlew), ":" + rel_mod.replace("/", ":") + ":test",
            "--tests", "*GenKeys.rotate", "-q",
        ]
    p = run_capture(cmd, cwd=root, timeout=timeout, env=env)
    if p is None:
        fail("执行 GenKeys#rotate 失败：无法启动构建命令")
    if p.returncode != 0:
        detail = _sanitize_build_output(decode(p.stdout)[-2500:] + "\n" + decode(p.stderr)[-2500:])
        fail("执行 GenKeys#rotate 失败（exit=%d）：\n%s" % (p.returncode, detail))


def rotate_keys(root, scaffold, default_password=DEFAULT_USER_PASSWORD,
                validity_days=KEY_VALIDITY_DAYS, skip_db=False):
    res_dir = key_resource_dir(root, scaffold)
    if res_dir is None:
        fail("未找到证书/密钥目录（cloud 应为 *-common/src/main/resources，single 应为 run/src/main/resources）")
    log("证书/密钥目录: %s" % res_dir.relative_to(root).as_posix())
    old_sm4_path = res_dir / "sm4.key"
    old_sm4 = old_sm4_path.read_bytes() if old_sm4_path.is_file() else None
    if old_sm4 is None or len(old_sm4) != 16:
        log("警告: 旧 sm4.key 缺失或长度异常，无法解密已有 ENC(...) 配置，将仅轮换证书/密钥文件")
        old_sm4 = None

    state_dir = root / STATE_DIR
    state_dir.mkdir(parents=True, exist_ok=True)
    tmp_dir = state_dir / "keys-gen"
    if tmp_dir.exists():
        shutil.rmtree(tmp_dir)
    tmp_dir.mkdir(parents=True)
    result_file = state_dir / "key-rotate-result.txt"
    if result_file.exists():
        result_file.unlink()

    log("正在调用 GenKeys#rotate 生成项目专属证书/密钥（首次执行需构建测试代码，可能需要 1~2 分钟）...")
    run_key_generator(root, scaffold, tmp_dir, result_file, default_password, validity_days)
    missing = [n for n in KEY_FILE_NAMES if not (tmp_dir / n).is_file() or (tmp_dir / n).stat().st_size == 0]
    if missing or not result_file.is_file():
        shutil.rmtree(tmp_dir, ignore_errors=True)
        fail("GenKeys#rotate 未生成完整结果，缺少: %s" % (", ".join(missing) if missing else "result 文件"))
    new_hash = ""
    for line in result_file.read_text(encoding="utf-8", errors="replace").splitlines():
        if line.startswith("password="):
            new_hash = line.split("=", 1)[1].strip()
            break
    if not new_hash:
        shutil.rmtree(tmp_dir, ignore_errors=True)
        fail("未能从 GenKeys#rotate 结果中读取默认密码密文")
    try:
        for name in KEY_FILE_NAMES:
            shutil.copyfile(tmp_dir / name, res_dir / name)
    finally:
        shutil.rmtree(tmp_dir, ignore_errors=True)
        if result_file.exists():
            result_file.unlink()
    new_sm4 = (res_dir / "sm4.key").read_bytes()
    if len(new_sm4) != 16:
        fail("生成的 sm4.key 长度异常: %d" % len(new_sm4))
    log("证书/密钥已轮换: jwt.jks / rsa.jks / sm2.jks / sm3.key / sm4.key（证书有效期 %d 天）" % validity_days)

    if old_sm4:
        changed, enc_count = rewrite_enc_in_configs(root, old_sm4, new_sm4)
        if enc_count:
            log("已用新 sm4.key 重新加密 %d 处 ENC(...) 配置: %s" % (enc_count, ", ".join(changed)))
        else:
            log("配置中未发现 ENC(...) 密文，无需重新加密")

    sql_file = root / "_ini" / "pgsql" / "taybct.sql"
    if sql_file.is_file():
        text = sql_file.read_bytes().decode("utf-8")
        new_text, n = rewrite_sql_sys_user_passwords(text, new_hash)
        if n:
            sql_file.write_bytes(new_text.encode("utf-8"))
            log("已重置 _ini/pgsql/taybct.sql 中 sys_user 密码: %d 行" % n)
        else:
            log("警告: _ini/pgsql/taybct.sql 中未找到 sys_user INSERT 语句，跳过")
    else:
        log("警告: 未找到 _ini/pgsql/taybct.sql")

    if scaffold == "cloud":
        db_path = root / "_ini" / "sqlite" / "taybct.db"
        try:
            n = update_sqlite_sys_user_password(db_path, new_hash)
            if n is None:
                log("警告: _ini/sqlite/taybct.db 中未找到 sys_user 表")
            else:
                log("已重置 _ini/sqlite/taybct.db 中 sys_user 密码: %d 行" % n)
        except Exception as e:
            log("警告: 更新 _ini/sqlite/taybct.db 失败: %s" % e)

    state_info = {
        "rotatedAt": time.strftime("%Y-%m-%dT%H:%M:%S%z"),
        "defaultPasswordReset": default_password,
        "validityDays": validity_days,
        "files": {n: sha256_file(res_dir / n) for n in KEY_FILE_NAMES},
    }
    (state_dir / KEY_STATE_FILE).write_text(json.dumps(state_info, ensure_ascii=False, indent=2), encoding="utf-8")

    if not skip_db:
        update_pg_sys_user_password(root, scaffold, new_hash, ports=active_ports(root))
    return {"password": new_hash, "default_password": default_password, "resource_dir": str(res_dir)}


def cmd_keys_status(args):
    root, scaffold, _spec = load_project(args.dir)
    ks = key_status(root, scaffold)
    log("项目: %s（脚手架: %s）" % (root.name, scaffold))
    if ks["dir"]:
        log("证书/密钥目录: %s" % ks["dir"].relative_to(root).as_posix())
    for name in KEY_FILE_NAMES:
        if name in ks["missing"]:
            state = "缺失"
        elif name in ks["bundled"]:
            state = "脚手架默认（公开，不安全）"
        elif name in ks["rotated"]:
            state = "项目专属"
        else:
            state = "未知（缺少基线指纹）"
        log("  %-8s %-24s sha256=%s" % (name, state, ks["hashes"].get(name, "-")[:16]))
    if ks["needs_rotation"]:
        log("建议: 执行 python taybct.py keys rotate（或首次 python taybct.py init 自动轮换）")
    else:
        log("状态: 已使用项目专属证书/密钥")
    return 0


def cmd_keys_rotate(args):
    root, scaffold, _spec = load_project(args.dir)
    log("项目: %s（脚手架: %s）" % (root.name, scaffold))
    rotated = rotate_keys(root, scaffold, default_password=args.default_password,
                          validity_days=args.validity_days, skip_db=args.skip_db)
    log("完成: 证书/密钥已轮换；sys_user 全部用户密码已重置为 %s（SM3 摘要 + SM4 加密）"
        % rotated["default_password"])
    return 0


def cmd_init(args):
    root, scaffold, _spec = load_project(args.dir)
    compose = root / "docker-compose.yml"
    if not compose.is_file():
        fail("缺少 docker-compose.yml: %s" % compose)

    requested, profiles = resolve_services(scaffold, args.with_extras)

    ok, why = docker_available()
    if not ok:
        fail(why)

    log("项目: %s（脚手架: %s，框架版本: %s）" % (root.name, scaffold, project_version(root) or "unknown"))

    rotated = None
    ks = key_status(root, scaffold)
    if args.keep_keys:
        if ks["needs_rotation"]:
            log("警告: --keep-keys 已指定，保留脚手架随附的公开默认证书/密钥（任何人可解密或伪造，禁止用于共享环境/生产；建议尽快执行 python taybct.py keys rotate）")
        else:
            log("证书/密钥已为项目专属，--keep-keys 保持不变")
    elif ks["needs_rotation"]:
        if ks["missing"]:
            log("检测到证书/密钥缺失（%s），自动生成项目专属证书/密钥..." % ", ".join(ks["missing"]))
        else:
            log("检测到脚手架随附的公开默认证书/密钥（%s），自动轮换为项目专属证书/密钥..." % ", ".join(ks["bundled"] or ["manifest 缺失"]))
        rotated = rotate_keys(root, scaffold, default_password=args.default_password, skip_db=True)
    else:
        log("证书/密钥已为项目专属（非脚手架默认），跳过轮换；如需重新轮换请执行: python taybct.py keys rotate")

    ports, remaps, running_map = resolve_service_ports(root, scaffold, requested)
    save_ports_state(root, ports)
    for svc, key, default_port, chosen, cport, reused in remaps:
        if not reused:
            log("端口冲突: 默认端口 %d 已被占用，%s 改用宿主机端口 %d（映射 %d -> 容器 %d，已记录 .taybct/ports.json）"
                % (default_port, svc, chosen, chosen, cport))

    if scaffold == "single":
        sync_single_datasource_port(root, port_of(ports, "postgres"))

    def _svc_ports(svc):
        return "/".join(str(ports.get(key, default_host)) for key, default_host, _c in SERVICE_PUBLISHED[svc])

    to_start = []
    for svc in requested:
        container = "taybct-%s-%s" % (scaffold, svc)
        if container_running(container):
            log("%s 容器已在运行（宿主机端口 %s）" % (svc, _svc_ports(svc)))
        else:
            to_start.append(svc)

    if to_start:
        if "logstash" in to_start:
            ensure_logstash_drivers(root, allow_download=not args.no_pull)
        ensure_service_images(root, to_start, registry_arg=args.registry,
                              timeout=args.pull_timeout, allow_pull=not args.no_pull)
        base = compose_base(root, scaffold)
        for prof in profiles:
            base += ["--profile", prof]
        cmd = base + ["up", "-d", "--pull", "never"] + to_start
        env = dict(os.environ)
        env.update(ports_env(ports))
        if scaffold == "single" and not os.environ.get("TAYBCT_LOGSTASH_JDBC_URL"):
            pg_port = port_of(ports, "postgres")
            if pg_port != 5432:
                env["TAYBCT_LOGSTASH_JDBC_URL"] = "jdbc:postgresql://host.docker.internal:%d/taybct" % pg_port
        log("启动容器: " + " ".join(to_start))
        p = run_capture(cmd, cwd=root, timeout=600, env=env)
        if p is not None and p.returncode != 0 and "--pull" in decode(p.stderr):
            # 旧版 Docker Compose 不支持 --pull never，回退重试
            cmd = base + ["up", "-d"] + to_start
            p = run_capture(cmd, cwd=root, timeout=600, env=env)
        if p is None or p.returncode != 0:
            fail("docker compose up 失败: %s" % (decode(p.stderr)[-800:] if p else "docker 不可用"))

    for svc in requested:
        if svc in to_start:
            log("等待 %s 就绪（端口 %s）..." % (svc, _svc_ports(svc)))
            if not wait_service(svc, args.timeout, ports, scaffold):
                fail("%s 在 %d 秒内未就绪，请检查: docker logs taybct-%s-%s" % (svc, args.timeout, scaffold, svc))

    if "rabbitmq" in requested:
        ensure_rabbitmq_delayed_plugin(root, scaffold, allow_download=not args.no_pull)

    if "elasticsearch" in requested:
        tpl_ok, tpl_why = apply_es_index_template(root, ports)
        if not tpl_ok:
            log("警告: 应用 Elasticsearch 索引模板失败（%s）；Logstash 仍会动态建索引，但时间字段格式可能与 ESApiLog 不一致" % tpl_why)

    nacos_ok = True
    if scaffold == "cloud" and not args.skip_nacos:
        nacos_ok = import_nacos_configs(root, ports)

    if not args.skip_db:
        init_database(root, scaffold, rotated_hash=rotated["password"] if rotated else None, ports=ports)
    elif rotated:
        log("警告: 已指定 --skip-db：SQLite / _ini/pgsql/taybct.sql 中的 sys_user 密码已更新，但运行中的 PostgreSQL 库未更新（重新登录异常时可执行 python taybct.py keys rotate）")

    if rotated:
        log("默认用户密码已重置为 %s（sys_user 全部用户，SM3 摘要 + SM4 加密）；首次登录后请及时修改" % rotated["default_password"])
    log("初始化完成。中间件入口：")
    if scaffold == "cloud":
        log("  Nacos     http://127.0.0.1:%d （控制台 nacos / nacos） / http://127.0.0.1:%d/nacos （OpenAPI，命名空间 %s，分组 %s）"
            % (port_of(ports, "nacos_console"), port_of(ports, "nacos"), NACOS_NAMESPACE, NACOS_GROUP))
        log("  Redis     127.0.0.1:%d（db 5）" % port_of(ports, "redis"))
        log("  PostgreSQL 127.0.0.1:%d/%s（postgres / password；cloud 默认使用 _ini/sqlite/taybct.db）" % (port_of(ports, "postgres"), PG_DB))
    else:
        log("  Redis     127.0.0.1:%d（db 5）" % port_of(ports, "redis"))
        log("  PostgreSQL 127.0.0.1:%d/%s（postgres / password）" % (port_of(ports, "postgres"), PG_DB))
    if "elasticsearch" in requested:
        log("  Elasticsearch http://127.0.0.1:%d（单节点、本地关闭安全认证；索引 taybct_api_log）" % port_of(ports, "elasticsearch"))
    if "logstash" in requested:
        log("  Logstash  http://127.0.0.1:%d（同步 api_log 表 -> taybct_api_log；详见 _ini/logstash/README.md）" % port_of(ports, "logstash"))
    if "rustfs" in requested:
        log("  RustFS    S3 http://127.0.0.1:%d / 控制台 http://127.0.0.1:%d（access-key taybct / secret-key dGF5YmN0Cg==）"
            % (port_of(ports, "rustfs"), port_of(ports, "rustfs_console")))
        log("            启用对象存储：将文件配置中的 taybct.file.type 改为 rustfs（bucket 默认 taybct，首次上传自动建桶）")
    if any(ports.get(k, d) != d for svc in requested for k, d, _c in SERVICE_PUBLISHED[svc]):
        log("宿主机端口映射已记录: .taybct/ports.json（后续 init/run 自动沿用）")
    log("下一步: python taybct.py run")
    if scaffold == "cloud" and not nacos_ok:
        return 1
    return 0


# ---------------------------------------------------------------------------
# run
# ---------------------------------------------------------------------------

def state_path(root):
    return root / STATE_DIR / RUN_STATE_FILE


def load_state(root):
    p = state_path(root)
    if not p.is_file():
        return []
    try:
        data = json.loads(p.read_text(encoding="utf-8"))
    except Exception:
        return []
    return data.get("processes", [])


def save_state(root, processes):
    p = state_path(root)
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps({"processes": processes}, ensure_ascii=False, indent=2), encoding="utf-8")


def clear_state(root):
    p = state_path(root)
    if p.exists():
        p.unlink()


def pid_alive(pid):
    if os.name == "nt":
        p = run_capture(["tasklist", "/FI", "PID eq %d" % pid, "/NH"], timeout=15)
        return p is not None and str(pid) in decode(p.stdout)
    try:
        os.kill(pid, 0)
        return True
    except OSError:
        return False


def terminate_pid(pid):
    if os.name == "nt":
        run_capture(["taskkill", "/F", "/T", "/PID", str(pid)], timeout=30)
        return
    try:
        os.killpg(os.getpgid(pid), signal.SIGTERM)
    except OSError:
        try:
            os.kill(pid, signal.SIGTERM)
        except OSError:
            return
    deadline = time.time() + 8
    while time.time() < deadline:
        if not pid_alive(pid):
            return
        time.sleep(0.3)
    try:
        os.killpg(os.getpgid(pid), signal.SIGKILL)
    except OSError:
        pass


def stop_processes(root, quiet=False):
    procs = load_state(root)
    stopped = 0
    for item in procs:
        pid = item.get("pid")
        if pid and pid_alive(pid):
            terminate_pid(pid)
            stopped += 1
            if not quiet:
                log("已停止 %s (pid=%d)" % (item.get("name", "?"), pid))
    clear_state(root)
    if procs and not quiet:
        log("共停止 %d 个进程" % stopped)
    return stopped


def java_executable():
    java_home = os.environ.get("JAVA_HOME")
    if java_home:
        candidate = Path(java_home) / "bin" / ("java.exe" if os.name == "nt" else "java")
        if candidate.is_file():
            return str(candidate)
    found = shutil.which("java")
    if found:
        return found
    fail("未找到 java：请设置 JAVA_HOME 或把 JDK 21 加入 PATH")


def find_module_dir(root, pattern):
    matches = sorted(p for p in root.glob(pattern) if p.is_dir())
    return matches[0] if matches else None


SINGLE_MAIN_CLASS = "io.github.taybct.single.RunApplication"
SINGLE_JVM_FLAGS = [
    # single 的 bootstrap.yml 需按 bootstrap 加载，并关闭 Nacos 客户端（single 为本地配置模式）
    "-Dspring.cloud.bootstrap.enabled=true",
    "-Dspring.cloud.nacos.config.enabled=false",
    "-Dspring.cloud.nacos.discovery.enabled=false",
]


def prepare_single_launch(root, jar, java):
    """single：tools 模式解包 + 平坦 classpath 启动，规避嵌套 jar 下 bcprov 验签与 bootstrap 加载问题。"""
    extract_dir = root / STATE_DIR / "extract" / "run"
    if extract_dir.exists():
        shutil.rmtree(extract_dir)
    extract_dir.mkdir(parents=True, exist_ok=True)
    log("解包 single 运行包（java -Djarmode=tools extract）...")
    p = run_capture([java, "-Djarmode=tools", "-jar", str(jar), "extract", "--destination", str(extract_dir)], timeout=180)
    if p is None or p.returncode != 0:
        fail("解包 %s 失败: %s" % (jar.name, decode(p.stderr)[-500:] if p else "java 不可用"))
    main_jar = extract_dir / jar.name
    if not main_jar.is_file():
        jars = [x for x in extract_dir.glob("*.jar") if x.is_file()]
        if not jars:
            fail("解包后未找到主 jar: %s" % extract_dir)
        main_jar = jars[0]
    main_class = SINGLE_MAIN_CLASS
    try:
        with zipfile.ZipFile(main_jar) as z:
            manifest = z.read("META-INF/MANIFEST.MF").decode("utf-8", errors="replace")
        # 解包后的主 jar 主类在 Main-Class，未解包的 Spring Boot 包在 Start-Class；先解折叠续行再取
        unfolded = re.sub(r"\r?\n ", "", manifest)
        for key in ("Start-Class", "Main-Class"):
            m = re.search(r"^%s:\s*(\S+)\s*$" % re.escape(key), unfolded, re.M)
            if m and not m.group(1).endswith(("JarLauncher", "PropertiesLauncher")):
                main_class = m.group(1)
                break
    except Exception:
        pass
    cp_sep = ";" if os.name == "nt" else ":"
    cp = str(main_jar) + cp_sep + str(extract_dir / "lib" / "*")
    return ["-cp", cp, main_class]


def find_jar(module_dir):
    tdir = module_dir / "target"
    if not tdir.is_dir():
        return None
    jars = [
        p for p in tdir.glob("*.jar")
        if not p.name.endswith(("-sources.jar", "-javadoc.jar", "-plain.jar")) and not p.name.startswith("original-")
    ]
    if not jars:
        return None
    preferred = [p for p in jars if p.name.startswith(module_dir.name + "-")]
    candidates = preferred or jars
    return max(candidates, key=lambda p: p.stat().st_mtime)


def build_project(root):
    log_file = root / "logs" / "run" / "build.log"
    log_file.parent.mkdir(parents=True, exist_ok=True)
    mvn = shutil.which("mvn")
    if not mvn and (root / "mvnw.cmd").is_file():
        mvn = str(root / "mvnw.cmd")
    if mvn:
        cmd = [mvn, "-B", "-DskipTests", "package"]
        tool = "Maven"
    else:
        gradlew = root / ("gradlew.bat" if os.name == "nt" else "gradlew")
        if not gradlew.is_file():
            fail("未找到 mvn / gradlew，无法构建项目")
        cmd = [str(gradlew), "build", "-x", "test"]
        tool = "Gradle"
    log("%s 构建中（日志: logs/run/build.log）..." % tool)
    start = time.time()
    with open(log_file, "wb") as f:
        p = subprocess.run(cmd, cwd=str(root), stdout=f, stderr=subprocess.STDOUT)
    if p.returncode != 0:
        tail = "\n".join(log_file.read_text(encoding="utf-8", errors="replace").splitlines()[-40:])
        fail("%s 构建失败（exit=%d），构建日志末尾：\n%s" % (tool, p.returncode, tail))
    log("%s 构建完成（%.0fs）" % (tool, time.time() - start))


def resolve_run_targets(root, scaffold, modules_arg):
    if scaffold == "single":
        module_dir = root / "run"
        if not module_dir.is_dir():
            fail("未找到 single 启动模块目录: %s" % module_dir)
        return [{"name": "run", "dir": module_dir, "port": 9102}]
    names = [m.strip() for m in (modules_arg or DEFAULT_CLOUD_MODULES).split(",") if m.strip()]
    targets = []
    for name in names:
        if name not in CLOUD_MODULES:
            fail("未知模块: %s（可用: %s）" % (name, ", ".join(CLOUD_MODULES)))
        disp, pattern, port = CLOUD_MODULES[name]
        module_dir = find_module_dir(root, pattern)
        if module_dir is None:
            fail("未找到模块目录（pattern=%s），请确认项目结构完整" % pattern)
        targets.append({"name": disp, "dir": module_dir, "port": port})
    return targets


def tail_text(path, n=30):
    try:
        lines = Path(path).read_text(encoding="utf-8", errors="replace").splitlines()
    except OSError:
        return ""
    return "\n".join(lines[-n:])


def middleware_jvm_args(scaffold, ports):
    """按 .taybct/ports.json 生成中间件连接覆盖参数（仅非默认端口时注入）。"""
    args = []
    if scaffold == "cloud" and port_of(ports, "nacos") != 8848:
        addr = "127.0.0.1:%d" % port_of(ports, "nacos")
        args.append("-Dspring.cloud.nacos.config.server-addr=" + addr)
        args.append("-Dspring.cloud.nacos.discovery.server-addr=" + addr)
    if port_of(ports, "redis") != 6379:
        args.append("-Dspring.data.redis.port=%d" % port_of(ports, "redis"))
    if port_of(ports, "rabbitmq") != 5672:
        args.append("-Dspring.rabbitmq.port=%d" % port_of(ports, "rabbitmq"))
    if port_of(ports, "elasticsearch") != 9200:
        args.append("-Dspring.elasticsearch.uris=http://127.0.0.1:%d" % port_of(ports, "elasticsearch"))
    if port_of(ports, "rustfs") != 19000:
        args.append("-Dtaybct.file.rustfs.url=http://127.0.0.1:%d" % port_of(ports, "rustfs"))
    return args


def cmd_run(args):
    root, scaffold, _spec = load_project(args.dir)
    if args.stop:
        stopped = stop_processes(root)
        if stopped == 0:
            log("没有由本 CLI 启动且仍在运行的进程")
        return 0

    if load_state(root):
        alive = [x for x in load_state(root) if x.get("pid") and pid_alive(x["pid"])]
        if alive:
            log("检测到上次 run 启动的进程仍在运行，先停止...")
            stop_processes(root, quiet=True)
        else:
            clear_state(root)

    if not args.no_build:
        build_project(root)

    ports = active_ports(root)
    port_jvm = middleware_jvm_args(scaffold, ports)
    if port_jvm:
        log("检测到中间件自定义端口（.taybct/ports.json），已注入应用启动参数")

    targets = resolve_run_targets(root, scaffold, args.modules)
    java = java_executable()
    log_dir = root / "logs" / "run"
    log_dir.mkdir(parents=True, exist_ok=True)
    processes = []
    for t in targets:
        jar = find_jar(t["dir"])
        if jar is None:
            fail("未找到模块 %s 的可执行 jar（请去掉 --no-build 重新构建）" % t["name"])
        log_file = log_dir / (t["name"] + ".log")
        base_cmd = [java, "-Xms128m", "-Xmx512m", "-Dfile.encoding=UTF-8"]
        if scaffold == "single":
            cmd = base_cmd + SINGLE_JVM_FLAGS + port_jvm + prepare_single_launch(root, jar, java)
        else:
            cmd = base_cmd + port_jvm + ["-jar", str(jar)]
        kwargs = {}
        if os.name == "nt":
            kwargs["creationflags"] = getattr(subprocess, "CREATE_NEW_PROCESS_GROUP", 0)
        else:
            kwargs["start_new_session"] = True
        with open(log_file, "wb") as out:
            proc = subprocess.Popen(cmd, cwd=str(root), stdout=out, stderr=subprocess.STDOUT, stdin=subprocess.DEVNULL, **kwargs)
        entry = {"name": t["name"], "pid": proc.pid, "port": t["port"], "jar": str(jar), "log": str(log_file), "_proc": proc}
        processes.append(entry)
        save_state(root, [{k: v for k, v in x.items() if not k.startswith("_")} for x in processes])
        log("已启动 %s (pid=%d, 端口 %d, jar=%s)" % (t["name"], proc.pid, t["port"], jar.name))

    deadline = time.time() + args.wait
    pending = list(processes)
    ready = {}
    try:
        while pending and time.time() < deadline:
            for entry in list(pending):
                port = entry["port"]
                proc = entry["_proc"]
                if port_open(port):
                    ready[entry["name"]] = entry
                    pending.remove(entry)
                    log("%s 已就绪（http://localhost:%d）" % (entry["name"], port))
                elif proc.poll() is not None:
                    raise RuntimeError("模块 %s 启动失败（exit=%s），日志末尾：\n%s" % (
                        entry["name"], proc.returncode, tail_text(entry["log"])))
            if pending:
                time.sleep(2)
        if pending:
            sample = tail_text(pending[0]["log"])
            raise RuntimeError("等待模块就绪超时（%ds）: %s\n%s 日志末尾：\n%s" % (
                args.wait, ", ".join(x["name"] for x in pending), pending[0]["name"], sample))
    except RuntimeError as e:
        log(str(e))
        stop_processes(root, quiet=True)
        return 1

    log("全部模块已启动：")
    for entry in processes:
        log("  %-16s pid=%-6d http://localhost:%d" % (entry["name"], entry["pid"], entry["port"]))
    log("网关入口: http://localhost:9102/pureadmin/index.html （默认端口 9102）")
    log("日志目录: logs/run/    停止服务: python taybct.py run --stop")
    return 0


# ---------------------------------------------------------------------------
# images（离线镜像包导出 / 导入）
# ---------------------------------------------------------------------------

def images_for_scaffold(root, scaffold, with_extras):
    requested, _profiles = resolve_services(scaffold, with_extras)
    images = compose_service_images(root, requested)
    missing = [s for s in requested if s not in images]
    if missing:
        fail("docker-compose.yml 中以下服务缺少 image 定义: " + ", ".join(missing))
    return [images[s] for s in requested]


def cmd_images_save(args):
    root, scaffold, _spec = load_project(args.dir)
    ok, why = docker_available(need_compose=False)
    if not ok:
        fail(why)
    images = images_for_scaffold(root, scaffold, args.with_extras)
    for image in images:
        ok, err = ensure_image(image, registry_arg=args.registry,
                               timeout=args.pull_timeout, allow_pull=not args.no_pull)
        if not ok:
            fail("镜像 %s 未就绪：%s（可加 --registry 指定镜像源，或先配置 Docker 镜像加速）" % (image, err))

    if args.output:
        out = Path(args.output).expanduser().resolve()
    else:
        out = root / STATE_DIR / "images" / ("taybct-%s-local-images.tar" % scaffold)
    out.parent.mkdir(parents=True, exist_ok=True)
    log("导出镜像到 %s（共 %d 个：%s）..." % (out, len(images), ", ".join(images)))
    p = run_capture(["docker", "save", "-o", str(out)] + images, timeout=args.timeout)
    if p is None or p.returncode != 0:
        fail("docker save 失败: %s" % (decode(p.stderr)[-500:] if p else "docker 不可用"))
    size_mb = out.stat().st_size / (1024.0 * 1024.0) if out.is_file() else 0
    try:
        manifest = out.with_suffix(".txt")
        manifest.write_text(
            "Spring TayBct 离线镜像包（脚手架: %s，版本: %s）\n" % (scaffold, project_version(root) or "unknown")
            + "\n".join(images) + "\n"
            + "\n使用方式：将本 tar 拷到目标项目根的 .taybct/images/ 后执行\n"
            + "  python taybct.py images load\n"
            + "  python taybct.py init --no-pull\n",
            encoding="utf-8",
        )
    except OSError:
        pass
    log("已生成离线镜像包: %s（%.0f MB）" % (out, size_mb))
    log("目标机使用: 拷贝 *.tar 到 <项目根>/.taybct/images/ 后执行 python taybct.py images load && python taybct.py init --no-pull")
    return 0


def cmd_images_load(args):
    root, scaffold, _spec = load_project(args.dir)
    ok, why = docker_available(need_compose=False)
    if not ok:
        fail(why)
    if args.file:
        f = Path(args.file).expanduser()
        if not f.is_file():
            fail("找不到镜像包: %s" % f)
        files = [f]
    else:
        d = root / STATE_DIR / "images"
        files = sorted(d.glob("*.tar")) if d.is_dir() else []
        if not files:
            fail("未找到离线镜像包：请将 *.tar 放到 %s，或用 --file 指定" % d)
    for f in files:
        f = f.resolve()
        log("导入镜像包 %s ..." % f)
        p = run_capture(["docker", "load", "-i", str(f)], timeout=args.timeout)
        if p is None or p.returncode != 0:
            fail("docker load 失败: %s" % (decode(p.stderr)[-500:] if p else "docker 不可用"))
        for line in (decode(p.stdout) + "\n" + decode(p.stderr)).splitlines():
            if line.strip():
                log("  " + line.strip())
    requested, _profiles = resolve_services(scaffold, args.with_extras)
    images = compose_service_images(root, requested)
    missing = [img for svc, img in images.items() if not image_exists(img)]
    if missing:
        fail("导入完成后仍缺少镜像: %s（请确认 tar 与本脚手架的 docker-compose.yml 镜像一致）" % ", ".join(missing))
    log("镜像导入完成，可执行: python taybct.py init --no-pull")
    return 0


# ---------------------------------------------------------------------------
# verify
# ---------------------------------------------------------------------------

def check_compose_matrix(root, scaffold):
    """检查 docker-compose.yml 是否覆盖兼容矩阵中间件（required 必需项与带 local-dev 镜像的选装项）。"""
    matrix = root / "spec" / "compatibility-matrix.yaml"
    compose = root / "docker-compose.yml"
    if not matrix.is_file():
        return False, "缺少 spec/compatibility-matrix.yaml"
    if not compose.is_file():
        return False, "缺少 docker-compose.yml"
    mtext = matrix.read_text(encoding="utf-8")
    ctext = compose.read_text(encoding="utf-8")
    # compose 宿主机端口支持 ${TAYBCT_*_PORT:-默认值} 环境变量覆盖，校验时还原默认值再匹配矩阵
    ctext_ports = re.sub(r"\$\{[A-Za-z0-9_]+:-(\d+)\}", r"\1", ctext)

    entries = {}
    in_mw = False
    current = None
    for line in mtext.splitlines():
        if re.match(r"^middleware:\s*$", line):
            in_mw = True
            continue
        if not in_mw:
            continue
        if re.match(r"^\S", line):
            break
        sm = re.match(r"^  ([A-Za-z0-9_-]+):\s*$", line)
        if sm:
            current = sm.group(1)
            entries[current] = {"required": False, "images": [], "ports": []}
            continue
        if current is None:
            continue
        if re.match(r"^\s+required:\s*true\s*$", line):
            entries[current]["required"] = True
        im = re.search(r'^\s+image:\s*"?([^"\s]+)"?\s*$', line)
        if im:
            entries[current]["images"].append(im.group(1))
        pm = re.match(r"^\s+ports:\s*\[(.*)\]\s*$", line)
        if pm:
            entries[current]["ports"].extend(re.findall(r'"([^"]+)"', pm.group(1)))

    required = [k for k, v in entries.items() if v["required"]]
    if not required:
        return False, "兼容矩阵未解析到 required 中间件"
    problems = []
    for key in required:
        svc = COMPOSE_SERVICE_NAME.get(key, key)
        if not re.search(r"(?m)^  %s:\s*$" % re.escape(svc), ctext):
            problems.append("compose 缺少服务 %s（矩阵中间件 %s required=true）" % (svc, key))
            continue
        for image in entries[key]["images"]:
            if image not in ctext:
                problems.append("compose 未使用矩阵镜像 %s（%s）" % (image, key))
        for port in entries[key]["ports"]:
            if ('"%s"' % port) not in ctext_ports:
                problems.append("compose 未映射矩阵端口 %s（%s）" % (port, key))
    optional = [k for k, v in entries.items() if not v["required"] and v["images"]]
    for key in optional:
        svc = COMPOSE_SERVICE_NAME.get(key, key)
        if not re.search(r"(?m)^  %s:\s*$" % re.escape(svc), ctext):
            problems.append("compose 缺少选装服务 %s（矩阵中间件 %s）" % (svc, key))
            continue
        for image in entries[key]["images"]:
            if image not in ctext:
                problems.append("compose 未使用矩阵选装镜像 %s（%s）" % (image, key))
        for port in entries[key]["ports"]:
            if ('"%s"' % port) not in ctext_ports:
                problems.append("compose 未映射矩阵选装端口 %s（%s）" % (port, key))
    if problems:
        return False, "；".join(problems)
    detail = "必需中间件齐全: " + ", ".join(COMPOSE_SERVICE_NAME.get(k, k) for k in required)
    if optional:
        detail += "；选装镜像/端口一致: " + ", ".join(COMPOSE_SERVICE_NAME.get(k, k) for k in optional)
    return True, detail


def run_gate_script(root, script_name):
    script = root / script_name
    if not script.is_file():
        return False, "缺少 %s" % script_name
    p = run_capture([sys.executable, str(script)], cwd=root, timeout=180)
    if p is None:
        return False, "无法执行 %s" % script_name
    out = (decode(p.stdout) + decode(p.stderr)).strip()
    if p.returncode == 0:
        return True, out.splitlines()[-1] if out else "OK"
    return False, out[-600:] if out else ("exit=%d" % p.returncode)


def cmd_verify(args):
    root, scaffold, _spec = load_project(args.dir)
    results = []

    # 1. 规约文件
    spec_errs = []
    for rel in ("spec/framework-spec.json", "spec/changelog.json"):
        p = root / rel
        if not p.is_file():
            spec_errs.append("缺少 " + rel)
            continue
        try:
            json.loads(p.read_text(encoding="utf-8"))
        except Exception as e:
            spec_errs.append("%s 不是合法 JSON: %s" % (rel, e))
    matrix_p = root / "spec" / "compatibility-matrix.yaml"
    if not matrix_p.is_file() or "taybct-compatibility-matrix/1" not in matrix_p.read_text(encoding="utf-8", errors="ignore"):
        spec_errs.append("spec/compatibility-matrix.yaml 缺失或 schema 不正确")
    results.append(("spec 规约文件", not spec_errs, "；".join(spec_errs) if spec_errs else "framework-spec / compatibility-matrix / changelog"))

    # 2. AI 规约
    ai_errs = []
    for rel in ("AGENTS.md", "llms.txt"):
        p = root / rel
        if not p.is_file() or p.stat().st_size == 0:
            ai_errs.append("缺少或为空: " + rel)
    results.append(("AI 规约文件", not ai_errs, "；".join(ai_errs) if ai_errs else "AGENTS.md / llms.txt"))

    # 3. 两个检查脚本
    ok, detail = run_gate_script(root, "check-class-override.py")
    results.append(("check-class-override.py", ok, detail))
    ok, detail = run_gate_script(root, "check-version-sync.py")
    results.append(("check-version-sync.py", ok, detail))

    # 4. compose 与兼容矩阵一致性
    ok, detail = check_compose_matrix(root, scaffold)
    results.append(("docker-compose 与兼容矩阵", ok, detail))

    # 5. 证书/密钥是否仍为脚手架随附的公开默认值
    ks = key_status(root, scaffold)
    if ks["missing"]:
        results.append(("证书/密钥", "FAIL", "缺少证书/密钥文件: " + ", ".join(ks["missing"])))
    elif ks["needs_rotation"]:
        if ks["bundled"]:
            detail = "仍在使用脚手架随附的公开默认证书/密钥（%s）；请执行 python taybct.py keys rotate（首次 init 会自动轮换）" % ", ".join(ks["bundled"])
        else:
            detail = "无法确认证书/密钥已轮换（缺少 _ini/keys/bundled-fingerprints.json 或指纹未知）；请执行 python taybct.py keys rotate"
        results.append(("证书/密钥", "WARN", detail))
    else:
        results.append(("证书/密钥", "PASS", "已使用项目专属证书/密钥（非脚手架默认）"))

    counts = {"PASS": 0, "FAIL": 0, "WARN": 0}
    for name, status, detail in results:
        if isinstance(status, bool):
            status = "PASS" if status else "FAIL"
        if status not in counts:
            status = "FAIL"
        counts[status] += 1
        print("[%s] %s%s" % (status, name, (" — " + detail) if detail else ""))
    passed = counts["PASS"]
    total = passed + counts["FAIL"]
    summary = "verify: %d/%d 通过" % (passed, total)
    if counts["WARN"]:
        summary += "，%d 项警告" % counts["WARN"]
    print(summary)
    if counts["FAIL"]:
        return 1
    return 0


# ---------------------------------------------------------------------------
# doctor / upgrade / handover
# ---------------------------------------------------------------------------

def now_iso():
    return time.strftime("%Y-%m-%dT%H:%M:%S%z")


def make_check(cid, title, status, detail="", suggestion=""):
    return {"id": cid, "title": title, "status": status, "detail": detail, "suggestion": suggestion}


def _load_keys_state(root):
    p = root / STATE_DIR / KEY_STATE_FILE
    if not p.is_file():
        return {}
    try:
        data = json.loads(p.read_text(encoding="utf-8"))
    except Exception:
        return {}
    return data if isinstance(data, dict) else {}


def _find_java_cmd():
    java_home = os.environ.get("JAVA_HOME")
    if java_home:
        candidate = Path(java_home) / "bin" / ("java.exe" if os.name == "nt" else "java")
        if candidate.is_file():
            return str(candidate)
    return shutil.which("java")


def _static_checks(root, scaffold, spec):
    """项目静态门禁检查（verify 的公共部分，doctor 与 handover 复用）。"""
    checks = []
    errs = []
    for rel in ("spec/framework-spec.json", "spec/changelog.json"):
        p = root / rel
        if not p.is_file():
            errs.append("缺少 " + rel)
            continue
        try:
            json.loads(p.read_text(encoding="utf-8"))
        except Exception as e:
            errs.append("%s 不是合法 JSON: %s" % (rel, e))
    matrix_p = root / "spec" / "compatibility-matrix.yaml"
    if not matrix_p.is_file() or "taybct-compatibility-matrix/1" not in matrix_p.read_text(encoding="utf-8", errors="ignore"):
        errs.append("spec/compatibility-matrix.yaml 缺失或 schema 不正确")
    for rel in ("AGENTS.md", "llms.txt"):
        p = root / rel
        if not p.is_file() or p.stat().st_size == 0:
            errs.append("缺少或为空: " + rel)
    checks.append(make_check(
        "project", "项目规约文件", "FAIL" if errs else "PASS",
        "；".join(errs) if errs else "spec 三件套 + AGENTS.md / llms.txt 完整",
        "请从对应版本的 archetype 或发布包补齐缺失文件" if errs else ""))

    ok, detail = run_gate_script(root, "check-version-sync.py")
    checks.append(make_check(
        "version-sync", "版本一致性", "PASS" if ok else "FAIL", detail,
        "同步 pom.xml 与 gradle.properties 的版本属性，或执行 python taybct.py upgrade --to <目标版本>" if not ok else ""))

    pv = framework_version(root, spec)
    sv = (spec.get("framework") or {}).get("version", "")
    if ok and sv and pv and sv != pv:
        checks.append(make_check(
            "spec-version", "spec 版本元数据", "WARN",
            "spec/framework-spec.json version=%s 与项目框架版本 %s 不一致" % (sv, pv),
            "执行 python taybct.py upgrade --to %s --dry-run 核对，或手工同步 spec 元数据" % pv))

    ok, detail = run_gate_script(root, "check-class-override.py")
    checks.append(make_check(
        "class-override", "同包同名覆盖检查", "PASS" if ok else "FAIL", detail,
        "移除 io.github.taybct.tool.* / io.github.mangocrisp.* 下的覆盖类，改用框架扩展点" if not ok else ""))

    ok, detail = check_compose_matrix(root, scaffold)
    checks.append(make_check(
        "compose", "compose 与兼容矩阵", "PASS" if ok else "FAIL", detail,
        "同步 docker-compose.yml 与 spec/compatibility-matrix.yaml 的中间件镜像与端口" if not ok else ""))

    ks = key_status(root, scaffold)
    if ks["missing"]:
        checks.append(make_check(
            "keys", "证书/密钥", "FAIL", "缺少证书/密钥文件: " + ", ".join(ks["missing"]),
            "执行 python taybct.py keys rotate（或首次 python taybct.py init 自动轮换）"))
    elif ks["needs_rotation"]:
        if ks["bundled"]:
            detail = "仍在使用脚手架随附的公开默认证书/密钥（%s）" % ", ".join(ks["bundled"])
        elif ks["manifest"] is None or ks["unknown"]:
            detail = "无法确认证书/密钥已轮换（缺少基线指纹或指纹未知）"
        else:
            detail = "证书/密钥尚未轮换"
        checks.append(make_check("keys", "证书/密钥", "WARN", detail,
                                 "执行 python taybct.py keys rotate（或首次 python taybct.py init 自动轮换）"))
    else:
        kst = _load_keys_state(root)
        extra = ("，轮换时间 %s" % kst.get("rotatedAt")) if kst.get("rotatedAt") else ""
        checks.append(make_check("keys", "证书/密钥", "PASS", "已使用项目专属证书/密钥（非脚手架默认）" + extra))
    return checks


def _doctor_checks(root, scaffold, spec, deep=False):
    checks = _static_checks(root, scaffold, spec)
    procs = load_state(root)
    alive = []
    stale = []
    for item in procs:
        pid = item.get("pid")
        if pid and pid_alive(pid):
            alive.append(item)
        else:
            stale.append(item)

    warnings = []
    infos = []
    state_dir = root / STATE_DIR
    if state_dir.is_dir():
        ports_file = state_dir / PORTS_STATE_FILE
        if ports_file.is_file():
            try:
                data = json.loads(ports_file.read_text(encoding="utf-8"))
            except Exception as e:
                warnings.append("ports.json 不是合法 JSON: %s" % e)
            else:
                raw = data.get("ports", data) if isinstance(data, dict) else {}
                if not isinstance(raw, dict):
                    warnings.append("ports.json 缺少 ports 字典")
                else:
                    for k, v in raw.items():
                        if k not in DEFAULT_PUBLISHED_PORTS:
                            warnings.append("ports.json 含未知端口键 %s" % k)
                            continue
                        try:
                            if not (1 <= int(v) <= 65535):
                                raise ValueError
                        except (TypeError, ValueError):
                            warnings.append("ports.json 端口值非法: %s=%r" % (k, v))
        run_file = state_dir / RUN_STATE_FILE
        if run_file.is_file():
            try:
                data = json.loads(run_file.read_text(encoding="utf-8"))
            except Exception as e:
                warnings.append("run.json 不是合法 JSON: %s" % e)
            else:
                if not isinstance(data, dict) or not isinstance(data.get("processes", []), list):
                    warnings.append("run.json 结构不正确")
        key_file = state_dir / KEY_STATE_FILE
        if key_file.is_file():
            try:
                data = json.loads(key_file.read_text(encoding="utf-8"))
            except Exception as e:
                warnings.append("keys.json 不是合法 JSON: %s" % e)
            else:
                if isinstance(data, dict) and data.get("rotatedAt"):
                    infos.append("证书轮换时间 %s" % data.get("rotatedAt"))
        if alive:
            infos.append("run 进程运行中: " + ", ".join(
                "%s(pid=%s, 端口 %s)" % (x.get("name"), x.get("pid"), x.get("port")) for x in alive))
            closed = [x for x in alive if x.get("port") and not port_open(x.get("port"))]
            if closed:
                warnings.append("进程存活但端口未监听: " + ", ".join(str(x.get("name")) for x in closed))
        elif stale:
            warnings.append("run.json 有 %d 条过期进程记录（进程已不存在）" % len(stale))
    else:
        infos.append("尚未初始化（无 .taybct/ 状态目录）")
    if warnings:
        checks.append(make_check("state", "本地状态文件", "WARN", "；".join(warnings + infos),
                                 "清理损坏状态：执行 python taybct.py run --stop，或删除对应 .taybct/*.json 后重新 init"))
    else:
        checks.append(make_check("state", "本地状态文件", "PASS", "；".join(infos) if infos else "未发现状态文件"))

    docker_ok, docker_why = docker_available()
    checks.append(make_check(
        "docker", "Docker 环境", "PASS" if docker_ok else "FAIL",
        "docker 与 docker compose v2 可用" if docker_ok else docker_why,
        "安装并启动 Docker Desktop（Linux 安装 docker-ce 与 compose 插件）" if not docker_ok else ""))

    java = _find_java_cmd()
    baseline = (spec.get("framework") or {}).get("baseline") or {}
    required_jdk = str(baseline.get("jdk", "21"))
    if not java:
        checks.append(make_check("java", "JDK 环境", "FAIL", "未找到 java（JAVA_HOME 与 PATH 均不可用）",
                                 "安装 JDK %s 并配置 JAVA_HOME" % required_jdk))
    else:
        jp = run_capture([java, "-version"], timeout=20)
        jtext = (decode(jp.stderr) + decode(jp.stdout)).strip() if jp is not None else ""
        m = re.search(r'version\s+"([^"]+)"', jtext)
        jver = m.group(1) if m else "unknown"
        parts = jver.split(".")
        major = parts[1] if parts and parts[0] == "1" and len(parts) > 1 else (parts[0] if parts else "")
        if major == required_jdk:
            checks.append(make_check("java", "JDK 环境", "PASS", "java %s（满足基线 JDK %s）" % (jver, required_jdk)))
        else:
            checks.append(make_check("java", "JDK 环境", "WARN", "java %s 与基线 JDK %s 不一致" % (jver, required_jdk),
                                     "设置 JAVA_HOME 指向 JDK %s 目录" % required_jdk))

    py_ver = "%d.%d.%d" % sys.version_info[:3]
    mvn = shutil.which("mvn")
    if not mvn:
        for cand in (root / "mvnw.cmd", root / "mvnw"):
            if cand.is_file():
                mvn = str(cand)
                break
    gradlew = root / ("gradlew.bat" if os.name == "nt" else "gradlew")
    has_gradle = gradlew.is_file()
    tool_detail = "python %s；mvn %s；gradlew %s" % (py_ver, "可用" if mvn else "未找到", "可用" if has_gradle else "未找到")
    if not mvn and not has_gradle:
        checks.append(make_check("tools", "构建工具链", "FAIL", tool_detail,
                                 "安装 Maven 或保留项目 gradlew，并确保 JDK %s 可用" % required_jdk))
    elif sys.version_info < (3, 9):
        checks.append(make_check("tools", "构建工具链", "WARN", tool_detail + "；Python 低于 3.9",
                                 "升级 Python 到 3.9+"))
    else:
        checks.append(make_check("tools", "构建工具链", "PASS", tool_detail))

    required_svcs = SCAFFOLD_SERVICES[scaffold]
    running_svcs = set()
    if not docker_ok:
        checks.append(make_check("middleware", "中间件容器", "SKIP", "Docker 不可用，跳过容器状态检查"))
    else:
        p = run_capture(["docker", "ps", "-a", "--filter", "name=^taybct-%s-" % scaffold,
                         "--format", "{{.Names}}\t{{.State}}\t{{.Status}}"], timeout=20)
        found = {}
        for line in decode(p.stdout if p is not None else "").splitlines():
            cols = line.split("\t")
            if len(cols) >= 2:
                found[cols[0]] = {"state": cols[1], "status": cols[2] if len(cols) > 2 else cols[1]}
        parts = []
        bad = []
        any_found = False
        required_names = {"taybct-%s-%s" % (scaffold, s) for s in required_svcs}
        for svc in required_svcs:
            cname = "taybct-%s-%s" % (scaffold, svc)
            info = found.get(cname)
            if not info:
                parts.append("%s=未创建" % svc)
                bad.append(svc)
                continue
            any_found = True
            if info["state"] == "running":
                running_svcs.add(svc)
                parts.append("%s=运行中" % svc)
                if "unhealthy" in info["status"]:
                    bad.append(svc + "(unhealthy)")
            else:
                parts.append("%s=%s" % (svc, info["state"]))
                bad.append(svc)
        extras = [n for n in sorted(found) if n not in required_names]
        if extras:
            parts.append("选装: " + ", ".join(
                "%s=%s" % (n.replace("taybct-%s-" % scaffold, ""), found[n]["state"]) for n in extras))
        if not bad:
            checks.append(make_check("middleware", "中间件容器", "PASS", "；".join(parts)))
        else:
            checks.append(make_check(
                "middleware", "中间件容器", "WARN", "；".join(parts),
                "执行 python taybct.py init 启动或修复中间件" if any_found else "执行 python taybct.py init 启动中间件"))

    ports = active_ports(root)
    saved_ports = load_ports_state(root)
    conflicts = []
    for svc in required_svcs:
        if svc in running_svcs:
            continue
        for key, _default_host, _cport in SERVICE_PUBLISHED[svc]:
            port = port_of(ports, key)
            if port_open(port):
                conflicts.append("%s 端口 %d 被其他进程占用" % (svc, port))
    if scaffold == "single":
        app_ports = [("run", 9102)]
    else:
        app_ports = [(n, CLOUD_MODULES[n][2]) for n in DEFAULT_CLOUD_MODULES.split(",")]
    alive_ports = {int(x.get("port")) for x in alive if x.get("port")}
    for name, port in app_ports:
        if port in alive_ports:
            continue
        if port_open(port):
            conflicts.append("应用端口 %s(%d) 被其他进程占用" % (name, port))
    remaps = ["%s=%d" % (k, v) for k, v in sorted(saved_ports.items()) if v != DEFAULT_PUBLISHED_PORTS.get(k)]
    remap_note = ("自定义端口: " + ", ".join(remaps)) if remaps else ""
    if conflicts:
        detail = "；".join(conflicts) + ("；" + remap_note if remap_note else "")
        checks.append(make_check(
            "ports", "端口占用", "WARN", detail,
            "中间件端口冲突可重新执行 python taybct.py init 自动改空闲端口；应用端口冲突请释放端口或执行 python taybct.py run --stop"))
    else:
        checks.append(make_check("ports", "端口占用", "PASS", ("未发现冲突；" + remap_note) if remap_note else "未发现冲突"))

    if deep:
        if not docker_ok:
            checks.append(make_check("connectivity", "中间件连通性", "SKIP", "Docker 不可用，跳过连通性探测"))
        elif not running_svcs:
            checks.append(make_check("connectivity", "中间件连通性", "SKIP", "中间件容器未运行，跳过连通性探测"))
        else:
            probes = []
            failed = []
            if "postgres" in running_svcs:
                cname = "taybct-%s-postgres" % scaffold
                r = run_capture([
                    "docker", "exec", "-e", "PGPASSWORD=" + PG_PASSWORD, cname,
                    "psql", "-h", "127.0.0.1", "-p", "5432", "-U", PG_USER, "-d", "postgres",
                    "-At", "-c", "SELECT 1",
                ], timeout=15)
                ok_pg = r is not None and r.returncode == 0 and "1" in decode(r.stdout)
                probes.append("postgres " + ("可用" if ok_pg else "不可用"))
                if not ok_pg:
                    failed.append("postgres")
            if "redis" in running_svcs:
                ok_redis = redis_ping(port_of(ports, "redis"))
                probes.append("redis " + ("可用" if ok_redis else "不可用"))
                if not ok_redis:
                    failed.append("redis")
            if "nacos" in running_svcs:
                code, _ = http_request(
                    "http://127.0.0.1:%d/nacos/v3/admin/core/state/liveness" % port_of(ports, "nacos"), timeout=3)
                ok_nacos = code == 200
                probes.append("nacos " + ("可用" if ok_nacos else "不可用"))
                if not ok_nacos:
                    failed.append("nacos")
            checks.append(make_check("connectivity", "中间件连通性", "FAIL" if failed else "PASS", "；".join(probes),
                                     "执行 python taybct.py init 重建或修复中间件" if failed else ""))
    return checks


def cmd_doctor(args):
    root, scaffold, spec = load_project(args.dir)
    checks = _doctor_checks(root, scaffold, spec, deep=args.deep)
    counts = {"PASS": 0, "WARN": 0, "FAIL": 0, "SKIP": 0}
    for c in checks:
        counts[c["status"]] = counts.get(c["status"], 0) + 1
    ok = counts["FAIL"] == 0 and (not args.strict or counts["WARN"] == 0)
    pv = framework_version(root, spec) or (spec.get("framework") or {}).get("version", "")
    payload = {
        "schema": "taybct-doctor/1",
        "generatedAt": now_iso(),
        "project": {
            "name": root.name,
            "root": str(root),
            "scaffold": scaffold,
            "version": pv,
            "specVersion": (spec.get("framework") or {}).get("version", ""),
        },
        "summary": {"pass": counts["PASS"], "warn": counts["WARN"], "fail": counts["FAIL"], "skip": counts["SKIP"], "total": len(checks)},
        "ok": ok,
        "checks": checks,
    }
    if args.json:
        print(json.dumps(payload, ensure_ascii=False, indent=2))
        return 0 if ok else 1
    log("doctor: %s（%s，框架 %s）" % (root.name, scaffold, pv or "unknown"))
    for c in checks:
        extra = (" — " + c["detail"]) if c["detail"] else ""
        if c.get("suggestion"):
            extra += "；建议: " + c["suggestion"]
        print("[%s] %s%s" % (c["status"], c["title"], extra))
    summary = "doctor: %d 项通过，%d 项警告，%d 项失败" % (counts["PASS"], counts["WARN"], counts["FAIL"])
    if counts["SKIP"]:
        summary += "，%d 项跳过" % counts["SKIP"]
    print(summary)
    return 0 if ok else 1


def _parse_semver(text):
    m = re.match(r"^(\d+)\.(\d+)\.(\d+)$", (text or "").strip())
    if not m:
        return None
    return tuple(int(x) for x in m.groups())


def _read_text_preserve(path):
    raw = path.read_bytes()
    text = raw.decode("utf-8", errors="replace")
    return text.replace("\r\n", "\n"), ("\r\n" in text)


def _write_text_preserve(path, text, crlf):
    normalized = text.replace("\r\n", "\n")
    if crlf:
        normalized = normalized.replace("\n", "\r\n")
    path.write_bytes(normalized.encode("utf-8"))


def _dump_json_like(original_text, data):
    out = json.dumps(data, ensure_ascii=False, indent=2)
    if original_text.endswith("\n"):
        out += "\n"
    return out


def _camel_to_kebab(name):
    return re.sub(r"([a-z0-9])([A-Z])", r"\1-\2", str(name)).lower()


def _yaml_set_block_scalar(lines, block, key, value):
    inside = False
    for i, line in enumerate(lines):
        if re.match(r"^%s:\s*$" % re.escape(block), line):
            inside = True
            continue
        if inside:
            if line and not line.startswith((" ", "\t")):
                break
            m = re.match(r"^(\s+%s:\s*)([\"']?)([^\"'\s#]+)([\"']?)(\s*(?:#.*)?)$" % re.escape(key), line)
            if m:
                q1 = m.group(2) or ""
                q2 = m.group(4) or q1
                new_line = m.group(1) + q1 + value + q2 + m.group(5)
                if new_line == line:
                    return False, lines
                lines[i] = new_line
                return True, lines
    return False, lines


def _yaml_set_coord_version(lines, keys, target):
    inside = False
    changed = []
    for i, line in enumerate(lines):
        if re.match(r"^distribution:\s*$", line):
            inside = True
            continue
        if inside and line and not line.startswith((" ", "\t")):
            break
        if not inside:
            continue
        m = re.match(r'^(\s+)([A-Za-z0-9_-]+)(:\s*")([^"]*):([^":]+)(".*)$', line)
        if not m or m.group(2) not in keys:
            continue
        oldver = m.group(5)
        if oldver != target and _parse_semver(oldver):
            lines[i] = m.group(1) + m.group(2) + m.group(3) + m.group(4) + ":" + target + m.group(6)
            if m.group(2) not in changed:
                changed.append(m.group(2))
    return changed, lines


def plan_upgrade(root, scaffold, spec, target, force=False):
    """生成升级计划（不写盘）。返回内部结构，_changes 含文件内容。"""
    current = framework_version(root, spec)
    out = {
        "schema": "taybct-upgrade/1",
        "generatedAt": now_iso(),
        "project": {"name": root.name, "root": str(root), "scaffold": scaffold},
        "from": current,
        "to": target,
        "targetEntry": None,
        "versionsInRange": [],
        "breaking": [],
        "warnings": [],
        "problems": [],
        "migrations": [],
        "manualConfirm": [],
        "handoverNotes": [],
        "_changes": [],
    }
    cur_t = _parse_semver(current)
    tgt_t = _parse_semver(target)
    if not tgt_t:
        out["problems"].append("目标版本格式不正确: %r（应为 x.y.z）" % target)
    if not cur_t:
        out["problems"].append("无法读取当前框架版本: %r（检查 pom.xml 项目版本与 spec/framework-spec.json）" % current)
    if not cur_t or not tgt_t:
        return out
    if tgt_t == cur_t:
        out["problems"].append("当前已是目标版本 %s，无需升级" % target)
        return out
    if tgt_t[:2] != cur_t[:2]:
        out["problems"].append("跨版本线升级（%s → %s）不支持自动处理，请按目标版本迁移文档手工升级" % (current, target))
        return out
    if tgt_t < cur_t and not force:
        out["problems"].append("目标版本 %s 低于当前版本 %s；如确需降级请加 --force" % (target, current))

    changelog_path = root / "spec" / "changelog.json"
    changelog = None
    if not changelog_path.is_file():
        out["problems"].append("缺少 spec/changelog.json")
    else:
        try:
            changelog = json.loads(changelog_path.read_text(encoding="utf-8"))
        except Exception as e:
            out["problems"].append("spec/changelog.json 不是合法 JSON: %s" % e)
    entries_all = []
    if isinstance(changelog, dict) and isinstance(changelog.get("entries"), list):
        entries_all = [e for e in changelog["entries"] if isinstance(e, dict)]
    ranged = []
    for e in entries_all:
        vt = _parse_semver(e.get("version"))
        if vt and cur_t < vt <= tgt_t:
            ranged.append((vt, e))
    ranged.sort(key=lambda x: x[0])
    entries = [e for _, e in ranged]
    out["versionsInRange"] = [e.get("version") for e in entries]
    target_entry = None
    for e in entries_all:
        if e.get("version") == target:
            target_entry = e
            break
    out["targetEntry"] = target_entry
    if target_entry is None:
        out["warnings"].append("spec/changelog.json 未包含目标版本 %s 的变更说明；请核对目标版本发布说明" % target)
    out["breaking"] = [e.get("version") for e in entries if e.get("breaking")]
    for e in entries:
        ev = e.get("version", "")
        for m in e.get("migrations") or []:
            if isinstance(m, dict):
                out["migrations"].append({
                    "version": ev, "type": m.get("type", ""),
                    "summary": m.get("summary", ""), "reference": m.get("reference", ""),
                })
        for t in e.get("manualConfirm") or []:
            out["manualConfirm"].append({"version": ev, "text": str(t)})
        for t in e.get("handover") or []:
            out["handoverNotes"].append({"version": ev, "text": str(t)})

    entry_baseline = (target_entry or {}).get("baseline") or {}

    pom_path = root / "pom.xml"
    if not pom_path.is_file():
        out["problems"].append("缺少 pom.xml")
    else:
        text, crlf = _read_text_preserve(pom_path)
        pat = re.compile(r"(<spring-taybct-tools\.version>\s*)([^<\s]+)(\s*</spring-taybct-tools\.version>)")
        m = pat.search(text)
        if not m:
            out["problems"].append("pom.xml 未找到 <spring-taybct-tools.version> 属性")
        elif m.group(2) != target:
            new_text = pat.sub(lambda mm: mm.group(1) + target + mm.group(3), text, count=1)
            if new_text != text:
                out["_changes"].append({
                    "file": "pom.xml", "path": pom_path, "new_text": new_text, "crlf": crlf,
                    "summary": "spring-taybct-tools.version: %s → %s" % (m.group(2), target),
                })

    gp_path = root / "gradle.properties"
    if not gp_path.is_file():
        out["problems"].append("缺少 gradle.properties")
    else:
        text, crlf = _read_text_preserve(gp_path)
        pat = re.compile(r"(?m)^(taybct-project\.spring-taybct-tools\.version=)(\S+)([ \t]*)$")
        m = pat.search(text)
        if not m:
            out["problems"].append("gradle.properties 未找到 taybct-project.spring-taybct-tools.version")
        elif m.group(2) != target:
            new_text = pat.sub(lambda mm: mm.group(1) + target + mm.group(3), text, count=1)
            if new_text != text:
                out["_changes"].append({
                    "file": "gradle.properties", "path": gp_path, "new_text": new_text, "crlf": crlf,
                    "summary": "taybct-project.spring-taybct-tools.version: %s → %s" % (m.group(2), target),
                })

    fs_path = root / "spec" / "framework-spec.json"
    if not fs_path.is_file():
        out["problems"].append("缺少 spec/framework-spec.json")
    else:
        text, crlf = _read_text_preserve(fs_path)
        try:
            data = json.loads(text)
        except Exception as e:
            out["problems"].append("spec/framework-spec.json 不是合法 JSON: %s" % e)
            data = None
        if isinstance(data, dict):
            diffs = []
            fw = data.setdefault("framework", {})
            if fw.get("version") != target:
                fw["version"] = target
                diffs.append("framework.version → %s" % target)
            dist = data.setdefault("distribution", {})
            for key in ("bom", "archetype"):
                val = dist.get(key)
                if isinstance(val, str) and ":" in val:
                    coord, _sep, oldver = val.rpartition(":")
                    if oldver != target and _parse_semver(oldver):
                        dist[key] = coord + ":" + target
                        diffs.append("distribution.%s → %s" % (key, target))
            baseline = fw.get("baseline")
            base_diffs = []
            if isinstance(baseline, dict) and isinstance(entry_baseline, dict):
                for k, v in entry_baseline.items():
                    if k in baseline and str(baseline.get(k)) != str(v):
                        baseline[k] = str(v)
                        base_diffs.append("%s=%s" % (k, v))
            if base_diffs:
                diffs.append("baseline: " + ", ".join(base_diffs))
            if diffs:
                new_text = _dump_json_like(text, data)
                if new_text != text:
                    out["_changes"].append({
                        "file": "spec/framework-spec.json", "path": fs_path, "new_text": new_text, "crlf": crlf,
                        "summary": "；".join(diffs),
                    })

    matrix_path = root / "spec" / "compatibility-matrix.yaml"
    if not matrix_path.is_file():
        out["problems"].append("缺少 spec/compatibility-matrix.yaml")
    else:
        text, crlf = _read_text_preserve(matrix_path)
        lines = text.split("\n")
        m_diffs = []
        changed, lines = _yaml_set_block_scalar(lines, "framework", "version", target)
        if changed:
            m_diffs.append("framework.version → %s" % target)
        coord_keys, lines = _yaml_set_coord_version(lines, ("bom", "archetype"), target)
        if coord_keys:
            m_diffs.append("distribution.%s → %s" % ("/".join(coord_keys), target))
        if isinstance(entry_baseline, dict):
            for k, v in entry_baseline.items():
                key = _camel_to_kebab(k)
                changed, lines = _yaml_set_block_scalar(lines, "baseline", key, str(v))
                if changed:
                    m_diffs.append("baseline.%s=%s" % (key, v))
        if m_diffs:
            new_text = "\n".join(lines)
            if new_text != text:
                out["_changes"].append({
                    "file": "spec/compatibility-matrix.yaml", "path": matrix_path, "new_text": new_text, "crlf": crlf,
                    "summary": "；".join(m_diffs),
                })

    if isinstance(changelog, dict) and changelog_path.is_file():
        text, crlf = _read_text_preserve(changelog_path)
        try:
            cdata = json.loads(text)
        except Exception:
            cdata = None
        if isinstance(cdata, dict):
            diffs = []
            if cdata.get("current") != target:
                cdata["current"] = target
                diffs.append("current → %s" % target)
            today = time.strftime("%Y-%m-%d")
            if diffs and cdata.get("updatedAt") != today:
                cdata["updatedAt"] = today
                diffs.append("updatedAt → %s" % today)
            if diffs:
                new_text = _dump_json_like(text, cdata)
                if new_text != text:
                    out["_changes"].append({
                        "file": "spec/changelog.json", "path": changelog_path, "new_text": new_text, "crlf": crlf,
                        "summary": "；".join(diffs),
                    })
    return out


def cmd_upgrade(args):
    root, scaffold, spec = load_project(args.dir)
    target = (args.to or "").strip()
    plan = plan_upgrade(root, scaffold, spec, target, force=args.force)
    problems = list(plan["problems"])
    warnings = list(plan["warnings"])
    if plan["breaking"] and not args.force:
        if args.dry_run:
            warnings.append("目标版本区间存在 breaking 变更（%s）；真正应用时需加 --force" % ", ".join(plan["breaking"]))
        else:
            problems.append("目标版本区间存在 breaking 变更（%s），请先阅读 migrations / manualConfirm；确认后再加 --force"
                            % ", ".join(plan["breaking"]))
    changes = plan["_changes"]
    public = {
        "schema": plan["schema"],
        "generatedAt": plan["generatedAt"],
        "project": plan["project"],
        "from": plan["from"],
        "to": plan["to"],
        "dryRun": bool(args.dry_run),
        "applied": False,
        "backupDir": "",
        "targetEntry": plan["targetEntry"],
        "versionsInRange": plan["versionsInRange"],
        "breaking": plan["breaking"],
        "warnings": warnings,
        "problems": problems,
        "changes": [{"file": c["file"], "summary": c["summary"]} for c in changes],
        "migrations": plan["migrations"],
        "manualConfirm": plan["manualConfirm"],
        "handoverNotes": plan["handoverNotes"],
        "checks": [],
        "nextSteps": [],
    }
    if problems:
        public["nextSteps"] = ["修正上述问题后重试"]
        if args.json:
            print(json.dumps(public, ensure_ascii=False, indent=2))
            return 1
        log("upgrade: %s → %s（%s）" % (plan["from"] or "unknown", target, scaffold))
        for p in problems:
            log("错误: " + p)
        return 1

    if not args.dry_run and changes:
        backup_dir = None
        if not args.no_backup:
            stamp = time.strftime("%Y%m%d-%H%M%S")
            backup_dir = root / STATE_DIR / "backup" / ("upgrade-%s-to-%s-%s" % (plan["from"], target, stamp))
            for c in changes:
                dest = backup_dir / c["file"]
                dest.parent.mkdir(parents=True, exist_ok=True)
                if c["path"].is_file():
                    shutil.copy2(c["path"], dest)
            public["backupDir"] = backup_dir.resolve().relative_to(root.resolve()).as_posix()
        for c in changes:
            _write_text_preserve(c["path"], c["new_text"], c["crlf"])
        public["applied"] = True

        checks = []
        ok, detail = run_gate_script(root, "check-version-sync.py")
        checks.append(make_check("version-sync", "版本一致性", "PASS" if ok else "FAIL", detail,
                                 "检查 pom.xml 与 gradle.properties 的版本属性" if not ok else ""))
        spec_errs = []
        for rel in ("spec/framework-spec.json", "spec/changelog.json"):
            try:
                json.loads((root / rel).read_text(encoding="utf-8"))
            except Exception as e:
                spec_errs.append("%s: %s" % (rel, e))
        checks.append(make_check("spec-json", "spec JSON 可解析", "FAIL" if spec_errs else "PASS",
                                 "；".join(spec_errs) if spec_errs else "framework-spec / changelog 合法"))
        public["checks"] = checks

    next_steps = []
    if args.dry_run:
        next_steps.append("确认无误后去掉 --dry-run 应用修改")
    if plan["migrations"]:
        next_steps.append("按 migrations 逐项处理（配置 / 代码 / SQL / 构建）")
    if plan["manualConfirm"] or plan["handoverNotes"]:
        next_steps.append("发布/交付前核对 manualConfirm 与 handoverNotes")
    next_steps.append("执行 python taybct.py doctor，然后 python taybct.py run 验证，提交前运行 python taybct.py verify")
    if public["backupDir"]:
        next_steps.append("如需回滚：用备份目录 %s 中的文件覆盖对应文件" % public["backupDir"])
    if any(c["status"] == "FAIL" for c in public["checks"]):
        next_steps.append("升级后检查未通过：按提示修复，或使用备份回滚")
    public["nextSteps"] = next_steps

    rc = 1 if any(c["status"] == "FAIL" for c in public["checks"]) else 0
    if args.json:
        print(json.dumps(public, ensure_ascii=False, indent=2))
        return rc
    state_text = "dry-run 预演" if args.dry_run else ("已应用" if public["applied"] else "未修改")
    log("upgrade: %s → %s（%s，%s）" % (plan["from"] or "unknown", target, scaffold, state_text))
    for w in warnings:
        log("警告: " + w)
    if changes:
        for c in changes:
            log(("计划修改: " if args.dry_run else "已修改: ") + c["file"] + " — " + c["summary"])
    else:
        log("无需修改文件")
    if public["backupDir"]:
        log("备份目录: " + public["backupDir"])
    if plan["targetEntry"]:
        log("目标版本 %s 变更（releaseNotes: %s）:" % (target, plan["targetEntry"].get("releaseNotes", "-")))
        for line in plan["targetEntry"].get("changes") or []:
            log("  - " + str(line))
    if plan["migrations"]:
        log("迁移项:")
        for m in plan["migrations"]:
            ref = ("（参考: %s）" % m["reference"]) if m["reference"] else ""
            log("  - [%s/%s] %s%s" % (m["version"], m["type"], m["summary"], ref))
    if plan["manualConfirm"]:
        log("需要人工确认:")
        for m in plan["manualConfirm"]:
            log("  - [%s] %s" % (m["version"], m["text"]))
    if plan["handoverNotes"]:
        log("交付/升级注意:")
        for m in plan["handoverNotes"]:
            log("  - [%s] %s" % (m["version"], m["text"]))
    for c in public["checks"]:
        log("[%s] %s — %s" % (c["status"], c["title"], c["detail"]))
    for s in next_steps:
        log("下一步: " + s)
    return rc


def _git_handover_info(root):
    if not (root / ".git").exists():
        return None

    def _git(*cmd):
        p = run_capture(["git"] + list(cmd), cwd=root, timeout=15)
        if p is None or p.returncode != 0:
            return ""
        return decode(p.stdout).strip()

    branch = _git("rev-parse", "--abbrev-ref", "HEAD")
    commit = _git("rev-parse", "--short", "HEAD")
    dirty = len([x for x in _git("status", "--porcelain").splitlines() if x.strip()])
    if not branch and not commit:
        return None
    return {"branch": branch, "commit": commit, "dirtyFiles": dirty}


def _handover_ports(svc, ports):
    items = []
    for key, default_host, cport in SERVICE_PUBLISHED[svc]:
        hp = port_of(ports, key)
        items.append({
            "key": key, "hostPort": hp, "containerPort": cport,
            "defaultPort": default_host, "remapped": hp != default_host,
        })
    return items


def build_handover_data(root, scaffold, spec):
    fw = spec.get("framework") or {}
    dist = spec.get("distribution") or {}
    fv = framework_version(root, spec) or fw.get("version", "")
    ports = active_ports(root)
    saved = load_ports_state(root)
    required = SCAFFOLD_SERVICES[scaffold]
    optional_names = ("rabbitmq", "elasticsearch", "logstash", "rustfs")
    images = compose_service_images(root, list(required) + list(optional_names))
    services = [{"name": svc, "image": images.get(svc, ""), "required": True, "ports": _handover_ports(svc, ports)}
                for svc in required]
    optional = [{"name": svc, "image": images.get(svc, ""), "required": False, "ports": _handover_ports(svc, ports)}
                for svc in optional_names]
    if scaffold == "single":
        modules = [{"name": "run", "port": 9102, "entry": True}]
    else:
        modules = [{"name": CLOUD_MODULES[n][0], "port": CLOUD_MODULES[n][2], "entry": n == "gateway"}
                   for n in DEFAULT_CLOUD_MODULES.split(",")]
    ks = key_status(root, scaffold)
    file_states = {}
    for name in KEY_FILE_NAMES:
        if name in ks["missing"]:
            file_states[name] = "missing"
        elif name in ks["bundled"]:
            file_states[name] = "bundled"
        elif name in ks["rotated"]:
            file_states[name] = "rotated"
        else:
            file_states[name] = "unknown"
    if ks["missing"]:
        kstatus = "missing"
    elif ks["needs_rotation"]:
        kstatus = "unrotated"
    else:
        kstatus = "rotated"
    kst = _load_keys_state(root)
    keys = {
        "status": kstatus,
        "dir": ks["dir"].relative_to(root).as_posix() if ks["dir"] else "",
        "files": file_states,
        "rotatedAt": kst.get("rotatedAt", ""),
        "validityDays": kst.get("validityDays"),
    }
    checks = _static_checks(root, scaffold, spec)
    counts = {"pass": 0, "warn": 0, "fail": 0}
    for c in checks:
        key = {"PASS": "pass", "WARN": "warn", "FAIL": "fail"}.get(c["status"])
        if key:
            counts[key] += 1
    latest = None
    cl_path = root / "spec" / "changelog.json"
    if cl_path.is_file():
        try:
            cdata = json.loads(cl_path.read_text(encoding="utf-8"))
            entries = [e for e in (cdata.get("entries") or []) if isinstance(e, dict)]
            for e in entries:
                if e.get("version") == fv:
                    latest = e
                    break
            if latest is None and entries:
                latest = entries[0]
        except Exception:
            latest = None
    upgrade_notes = {
        "version": (latest or {}).get("version", ""),
        "handover": list((latest or {}).get("handover") or []),
        "manualConfirm": list((latest or {}).get("manualConfirm") or []),
        "releaseNotes": (latest or {}).get("releaseNotes", ""),
    }
    remapped = {k: v for k, v in saved.items() if v != DEFAULT_PUBLISHED_PORTS.get(k)}
    remap_note = ["%s=%d（默认 %d）" % (k, v, DEFAULT_PUBLISHED_PORTS.get(k)) for k, v in sorted(remapped.items())]
    limits = [
        "本脚手架仅用于本地开发与验证，不连接、不操作生产环境（见 spec/framework-spec.json 的 no-production-actions 规则）；生产部署请按团队运维规范单独准备。",
        "本报告不记录任何密钥、口令或连接串明文；配置中的敏感值以实际环境变量 / 配置中心为准。",
        "本地端口映射只影响本机开发环境，生产端口与拓扑以运维规划为准。",
        "运行前请先执行 python taybct.py init 启动中间件并导入 Nacos / 数据库。",
    ]
    if kstatus != "rotated":
        limits.append("证书/密钥当前状态为 %s：禁止用于共享环境或生产，请执行 python taybct.py keys rotate 轮换为项目专属密钥。" % kstatus)
    if remap_note:
        limits.append("当前存在自定义端口映射（.taybct/ports.json）：%s；其他机器需重新 init 或显式配置 TAYBCT_*_PORT。" % "，".join(remap_note))
    docs_base = dist.get("docs", "")
    line = fw.get("line", "")
    docs = {
        "docs": docs_base,
        "quickstart": (docs_base.rstrip("/") + "/" + line + "/get-started/quickstart.html") if docs_base and line else "",
        "versionsManifest": dist.get("versionsManifest", ""),
        "releaseNotes": dist.get("releaseNotes", ""),
    }
    commands = [
        {"name": "初始化本地中间件", "command": "python taybct.py init"},
        {"name": "构建并后台启动应用", "command": "python taybct.py run"},
        {"name": "停止应用", "command": "python taybct.py run --stop"},
        {"name": "提交前门禁校验", "command": "python taybct.py verify"},
        {"name": "体检与排障（深探连通性）", "command": "python taybct.py doctor --deep"},
        {"name": "查看证书/密钥状态", "command": "python taybct.py keys status"},
        {"name": "轮换证书/密钥", "command": "python taybct.py keys rotate"},
        {"name": "升级框架版本（先预演）", "command": "python taybct.py upgrade --to <x.y.z> --dry-run"},
        {"name": "导出离线镜像包", "command": "python taybct.py images save"},
        {"name": "导入离线镜像包", "command": "python taybct.py images load"},
        {"name": "构建（Maven）", "command": "mvn -B clean package"},
        {"name": "构建（Gradle）", "command": "./gradlew build  # Windows: gradlew.bat build"},
    ]
    return {
        "schema": "taybct-handover/1",
        "generatedAt": now_iso(),
        "project": {
            "name": root.name,
            "root": str(root),
            "scaffold": scaffold,
            "frameworkVersion": fv,
            "line": line,
            "baseline": fw.get("baseline") or {},
            "git": _git_handover_info(root),
        },
        "services": services,
        "optionalServices": optional,
        "modules": modules,
        "commands": commands,
        "keys": keys,
        "portsState": {"stored": saved, "remapped": remapped},
        "checks": {"items": checks, "summary": counts},
        "upgradeNotes": upgrade_notes,
        "limits": limits,
        "docs": docs,
    }


def _md_escape(value):
    return str(value).replace("|", "\\|").replace("\n", " ")


def _md_table(headers, rows):
    lines = ["| " + " | ".join(headers) + " |", "| " + " | ".join("---" for _ in headers) + " |"]
    for row in rows:
        lines.append("| " + " | ".join(_md_escape(x) for x in row) + " |")
    return "\n".join(lines)


def render_handover_markdown(data):
    p = data["project"]
    bl = p.get("baseline") or {}
    out = []
    out.append("# Spring TayBct 项目交付说明（%s）" % p["name"])
    out.append("")
    out.append("> 由 `python taybct.py handover` 于 %s 生成，内容取自项目当前实际状态；报告不含任何密钥或口令明文。"
               % data["generatedAt"])
    out.append("")
    out.append("## 1. 项目概览")
    out.append("")
    rows = [
        ["项目目录", p["root"]],
        ["脚手架", p["scaffold"]],
        ["框架版本", p["frameworkVersion"] or "-"],
        ["版本线", p["line"] or "-"],
        ["JDK", bl.get("jdk", "-")],
        ["Spring Boot", bl.get("springBoot", "-")],
        ["Spring Cloud", bl.get("springCloud", "-")],
        ["Spring Cloud Alibaba", bl.get("springCloudAlibaba", "-")],
    ]
    git = p.get("git")
    if git:
        rows.append(["Git 分支", git.get("branch") or "-"])
        rows.append(["Git 提交", git.get("commit") or "-"])
        rows.append(["工作区未提交文件", ("%d 个" % git.get("dirtyFiles")) if git.get("dirtyFiles") else "干净"])
    out.append(_md_table(["项", "值"], rows))
    out.append("")
    out.append("## 2. 中间件与端口（本地开发）")
    out.append("")
    svc_rows = []
    for svc in data["services"]:
        port_text = ", ".join("%d→%d" % (x["hostPort"], x["containerPort"]) for x in svc["ports"])
        remap = "；".join("%s 已从默认 %d 重映射为 %d" % (x["key"], x["defaultPort"], x["hostPort"])
                         for x in svc["ports"] if x.get("remapped"))
        svc_rows.append([svc["name"], svc["image"] or "-", port_text, "必需" + (("（%s）" % remap) if remap else "")])
    out.append(_md_table(["服务", "镜像", "宿主机端口→容器端口", "备注"], svc_rows))
    out.append("")
    out.append("选装中间件（需要时执行 `python taybct.py init --with mq,es,logstash,rustfs`）：")
    out.append("")
    for svc in data.get("optionalServices") or []:
        port_text = ", ".join("%d→%d" % (x["hostPort"], x["containerPort"]) for x in svc["ports"])
        out.append("- `%s`：镜像 `%s`，端口 %s" % (svc["name"], svc["image"] or "-", port_text))
    out.append("")
    out.append("## 3. 应用模块与入口")
    out.append("")
    mod_rows = []
    for m in data["modules"]:
        mod_rows.append([m["name"], str(m["port"]), "入口" if m.get("entry") else "业务/支撑模块"])
    out.append(_md_table(["模块", "端口", "备注"], mod_rows))
    out.append("")
    entry = [m for m in data["modules"] if m.get("entry")]
    if entry:
        out.append("本地入口：`http://localhost:%d`（前端与接口路径按项目配置，前端示例见文档）。" % entry[0]["port"])
        out.append("")
    out.append("## 4. 启动与常用命令")
    out.append("")
    out.append("```bash")
    for c in data["commands"]:
        out.append("# " + c["name"])
        out.append(c["command"])
    out.append("```")
    out.append("")
    out.append("## 5. 证书与密钥状态")
    out.append("")
    ks = data["keys"]
    state_cn = {
        "rotated": "项目专属（已轮换）",
        "unrotated": "未轮换 / 无法确认（存在风险）",
        "missing": "文件缺失",
    }.get(ks["status"], ks["status"])
    out.append("- 状态：**%s**" % state_cn)
    if ks.get("dir"):
        out.append("- 目录：`%s`" % ks["dir"])
    if ks.get("rotatedAt"):
        out.append("- 轮换时间：%s" % ks["rotatedAt"])
    if ks.get("validityDays"):
        out.append("- 证书有效期：%s 天" % ks["validityDays"])
    out.append("")
    file_cn = {"rotated": "项目专属", "bundled": "脚手架默认（公开）", "missing": "缺失", "unknown": "未知"}
    out.append(_md_table(["文件", "状态"], [[n, file_cn.get(s, s)] for n, s in (ks.get("files") or {}).items()]))
    out.append("")
    if ks["status"] != "rotated":
        out.append("> 警告：证书/密钥尚未轮换为项目专属，禁止用于共享环境或生产；请执行 `python taybct.py keys rotate`。")
        out.append("")
    out.append("## 6. 交付前检查")
    out.append("")
    cs = data["checks"]["summary"]
    out.append("结果：%d 通过，%d 警告，%d 失败（对应 `python taybct.py verify` 的静态门禁）。" % (cs["pass"], cs["warn"], cs["fail"]))
    out.append("")
    for c in data["checks"]["items"]:
        line = "- [%s] %s — %s" % (c["status"], c["title"], c["detail"])
        if c.get("suggestion"):
            line += "；建议：%s" % c["suggestion"]
        out.append(line)
    out.append("")
    notes = data["upgradeNotes"]
    out.append("## 7. 升级与变更注意（当前版本 %s）" % (notes.get("version") or p["frameworkVersion"] or "-"))
    out.append("")
    if notes.get("handover"):
        out.append("交付/升级注意：")
        out.append("")
        for t in notes["handover"]:
            out.append("- " + str(t))
        out.append("")
    if notes.get("manualConfirm"):
        out.append("需要人工确认：")
        out.append("")
        for t in notes["manualConfirm"]:
            out.append("- " + str(t))
        out.append("")
    if not notes.get("handover") and not notes.get("manualConfirm"):
        out.append("当前版本无额外交付/人工确认项。")
        out.append("")
    out.append("## 8. 已知限制与安全提示")
    out.append("")
    for t in data["limits"]:
        out.append("- " + t)
    out.append("")
    out.append("## 9. 参考资料")
    out.append("")
    docs = data["docs"]
    if docs.get("quickstart"):
        out.append("- 5 分钟 Quickstart：%s" % docs["quickstart"])
    if docs.get("docs"):
        out.append("- 框架文档：%s" % docs["docs"])
    if docs.get("releaseNotes"):
        out.append("- 发布日志：%s" % docs["releaseNotes"])
    if docs.get("versionsManifest"):
        out.append("- 版本清单：%s" % docs["versionsManifest"])
    out.append("")
    return "\n".join(out)


def _display_path(root, path):
    try:
        return path.resolve().relative_to(root.resolve()).as_posix()
    except Exception:
        return str(path)


def _write_handover_zip(report_path, data, zip_path):
    zip_path.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(zip_path, "w", zipfile.ZIP_DEFLATED) as z:
        z.write(report_path, arcname=report_path.name)
        z.writestr("handover.json", json.dumps(data, ensure_ascii=False, indent=2) + "\n")


def cmd_handover(args):
    root, scaffold, spec = load_project(args.dir)
    if args.zip_output and not args.zip:
        fail("--zip-output 需要与 --zip 一起使用")
    report_path = Path(args.output or "HANDOVER.md")
    if not report_path.is_absolute():
        report_path = (root / report_path).resolve()
    if report_path.exists() and not args.force:
        fail("目标文件已存在: %s（如需覆盖请加 --force，或用 --output 指定其他路径）" % report_path)
    data = build_handover_data(root, scaffold, spec)
    md = render_handover_markdown(data)
    report_path.parent.mkdir(parents=True, exist_ok=True)
    report_path.write_bytes((md.replace("\r\n", "\n") + "\n").encode("utf-8"))
    zip_path = None
    if args.zip:
        if args.zip_output:
            zip_path = Path(args.zip_output)
            if not zip_path.is_absolute():
                zip_path = (root / zip_path).resolve()
        else:
            stamp = time.strftime("%Y%m%d-%H%M%S")
            zip_path = root / STATE_DIR / "handover" / (
                "taybct-handover-%s-%s-%s.zip" % (scaffold, data["project"]["frameworkVersion"] or "unknown", stamp))
        if zip_path.exists() and not args.force:
            fail("压缩包已存在: %s（加 --force 覆盖或指定 --zip-output）" % zip_path)
        _write_handover_zip(report_path, data, zip_path)
    report_rel = _display_path(root, report_path)
    zip_rel = _display_path(root, zip_path) if zip_path else ""
    payload = dict(data)
    payload["output"] = {"reportPath": report_rel, "zipPath": zip_rel}
    if args.json:
        print(json.dumps(payload, ensure_ascii=False, indent=2))
        return 0
    log("handover: %s（%s，框架 %s）" % (root.name, scaffold, data["project"]["frameworkVersion"] or "unknown"))
    cs = data["checks"]["summary"]
    log("交付前检查: %d 项通过，%d 项警告，%d 项失败" % (cs["pass"], cs["warn"], cs["fail"]))
    for c in data["checks"]["items"]:
        if c["status"] != "PASS":
            log("[%s] %s — %s" % (c["status"], c["title"], c["detail"]))
    log("已生成交接报告: %s" % report_rel)
    if zip_path:
        log("已打包: %s（内含 %s 与 handover.json）" % (zip_rel, report_path.name))
    if cs["fail"]:
        log("注意: 存在未通过的交付前检查，交付前请先处理")
    return 0


# ---------------------------------------------------------------------------
# main
# ---------------------------------------------------------------------------

def build_parser():
    parser = argparse.ArgumentParser(prog="taybct.py", description="Spring TayBct 本地开发 CLI（init / run / verify / doctor / upgrade / handover / keys / images）")
    sub = parser.add_subparsers(dest="command", required=True)

    p_init = sub.add_parser("init", aliases=["ini"], help="初始化本地开发环境与中间件")
    p_init.add_argument("--dir", help="项目根目录（默认当前目录 / 脚本所在目录）")
    p_init.add_argument("--with", dest="with_extras", default="", help="额外中间件（逗号分隔）: mq, es, logstash/elk, rustfs")
    p_init.add_argument("--skip-nacos", action="store_true", help="跳过 Nacos 命名空间与配置导入")
    p_init.add_argument("--skip-db", action="store_true", help="跳过数据库初始化")
    p_init.add_argument("--keep-keys", action="store_true", help="不轮换脚手架公开默认证书/密钥（不推荐；仅限本机临时调试，verify 会警告）")
    p_init.add_argument("--default-password", default=DEFAULT_USER_PASSWORD, help="轮换证书时重置 sys_user 的默认明文密码（默认 %s）" % DEFAULT_USER_PASSWORD)
    p_init.add_argument("--timeout", type=int, default=120, help="等待中间件就绪的秒数（默认 120）")
    p_init.add_argument("--registry", help="镜像源/私有仓库域名（如 docker.m.daocloud.io 或 harbor.example.com）；也可用环境变量 TAYBCT_IMAGE_REGISTRY（逗号分隔多个）")
    p_init.add_argument("--pull-timeout", type=int, default=DEFAULT_PULL_TIMEOUT, help="单个镜像源的拉取超时秒数（默认 %d）" % DEFAULT_PULL_TIMEOUT)
    p_init.add_argument("--no-pull", action="store_true", help="不联网拉取镜像，缺镜像则报错（离线场景先执行 python taybct.py images load）")
    p_init.set_defaults(func=cmd_init)

    p_run = sub.add_parser("run", help="本地构建并启动应用")
    p_run.add_argument("--dir", help="项目根目录")
    p_run.add_argument("--no-build", action="store_true", help="跳过构建，直接使用现有 jar")
    p_run.add_argument("--modules", help="cloud 启动模块（逗号分隔，默认 %s）" % DEFAULT_CLOUD_MODULES)
    p_run.add_argument("--wait", type=int, default=180, help="等待模块就绪的秒数（默认 180）")
    p_run.add_argument("--stop", action="store_true", help="停止由 run 启动的进程")
    p_run.set_defaults(func=cmd_run)

    p_verify = sub.add_parser("verify", help="提交前门禁校验")
    p_verify.add_argument("--dir", help="项目根目录")
    p_verify.set_defaults(func=cmd_verify)

    p_doctor = sub.add_parser("doctor", help="只读体检：环境 / 规约 / 中间件 / 端口 / 密钥，定位问题并给出修复建议")
    p_doctor.add_argument("--dir", help="项目根目录")
    p_doctor.add_argument("--deep", action="store_true", help="额外探测运行中中间件的连通性（Nacos / PostgreSQL / Redis）")
    p_doctor.add_argument("--strict", action="store_true", help="把 WARN 也视为失败（退出码 1）")
    p_doctor.add_argument("--json", action="store_true", help="输出机器可读 JSON（schema: taybct-doctor/1）")
    p_doctor.set_defaults(func=cmd_doctor)

    p_upgrade = sub.add_parser("upgrade", help="升级项目框架版本：同步 pom / gradle 版本与 spec 元数据，并输出目标版本迁移项")
    p_upgrade.add_argument("--dir", help="项目根目录")
    p_upgrade.add_argument("--to", required=True, help="目标框架版本（x.y.z，仅支持当前版本线内升级）")
    p_upgrade.add_argument("--dry-run", action="store_true", help="只预览修改与迁移项，不写文件")
    p_upgrade.add_argument("--force", action="store_true", help="允许 breaking 变更或降级（需自行确认 migrations / manualConfirm）")
    p_upgrade.add_argument("--no-backup", action="store_true", help="应用修改前不备份到 .taybct/backup/")
    p_upgrade.add_argument("--json", action="store_true", help="输出机器可读 JSON（schema: taybct-upgrade/1）")
    p_upgrade.set_defaults(func=cmd_upgrade)

    p_handover = sub.add_parser("handover", help="生成项目交付说明 HANDOVER.md，汇总版本 / 端口 / 密钥 / 检查状态 / 注意事项")
    p_handover.add_argument("--dir", help="项目根目录")
    p_handover.add_argument("--output", help="交接报告路径（默认项目根目录 HANDOVER.md）")
    p_handover.add_argument("--zip", action="store_true", help="同时打包 zip（默认 .taybct/handover/taybct-handover-<scaffold>-<版本>-<时间>.zip）")
    p_handover.add_argument("--zip-output", help="zip 输出路径（需配合 --zip）")
    p_handover.add_argument("--force", action="store_true", help="覆盖已存在的报告或 zip")
    p_handover.add_argument("--json", action="store_true", help="输出机器可读 JSON（schema: taybct-handover/1）")
    p_handover.set_defaults(func=cmd_handover)

    p_keys = sub.add_parser("keys", help="证书/密钥：查看状态 / 轮换（RSA、SM2、JWT、SM3、SM4）")
    keys_sub = p_keys.add_subparsers(dest="keys_action", required=True)
    p_ks = keys_sub.add_parser("status", help="查看证书/密钥是否仍为脚手架公开默认值")
    p_ks.add_argument("--dir", help="项目根目录")
    p_ks.set_defaults(func=cmd_keys_status)
    p_kr = keys_sub.add_parser("rotate", help="生成项目专属证书/密钥，重置 sys_user 密码并重新加密 ENC(...) 配置")
    p_kr.add_argument("--dir", help="项目根目录")
    p_kr.add_argument("--default-password", default=DEFAULT_USER_PASSWORD, help="重置 sys_user 的默认明文密码（默认 %s）" % DEFAULT_USER_PASSWORD)
    p_kr.add_argument("--validity-days", type=int, default=KEY_VALIDITY_DAYS, help="证书有效期天数（默认 %d）" % KEY_VALIDITY_DAYS)
    p_kr.add_argument("--skip-db", action="store_true", help="不更新运行中的 PostgreSQL 库 sys_user 密码（仅更新文件与 SQLite）")
    p_kr.set_defaults(func=cmd_keys_rotate)

    p_images = sub.add_parser("images", help="离线镜像包：导出 / 导入中间件镜像 tar（默认 .taybct/images/）")
    images_sub = p_images.add_subparsers(dest="images_action", required=True)

    p_save = images_sub.add_parser("save", help="导出中间件镜像为 tar")
    p_save.add_argument("--dir", help="项目根目录")
    p_save.add_argument("--with", dest="with_extras", default="", help="额外中间件（逗号分隔）: mq, es, logstash/elk, rustfs")
    p_save.add_argument("--output", help="输出 tar 路径（默认 .taybct/images/taybct-<scaffold>-local-images.tar）")
    p_save.add_argument("--registry", help="镜像源/私有仓库域名（如 docker.m.daocloud.io 或 harbor.example.com）")
    p_save.add_argument("--pull-timeout", type=int, default=DEFAULT_PULL_TIMEOUT, help="单个镜像源的拉取超时秒数（默认 %d）" % DEFAULT_PULL_TIMEOUT)
    p_save.add_argument("--no-pull", action="store_true", help="不联网，只打包本地已有镜像")
    p_save.add_argument("--timeout", type=int, default=900, help="docker save 超时秒数（默认 900）")
    p_save.set_defaults(func=cmd_images_save)

    p_load = images_sub.add_parser("load", help="导入离线镜像 tar")
    p_load.add_argument("--dir", help="项目根目录")
    p_load.add_argument("--file", help="镜像 tar 路径（默认扫描 .taybct/images/*.tar）")
    p_load.add_argument("--with", dest="with_extras", default="", help="额外中间件（逗号分隔）: mq, es, logstash/elk, rustfs")
    p_load.add_argument("--timeout", type=int, default=900, help="单个 tar 的 docker load 超时秒数（默认 900）")
    p_load.set_defaults(func=cmd_images_load)
    return parser


def main():
    parser = build_parser()
    args = parser.parse_args()
    return args.func(args) or 0


if __name__ == "__main__":
    sys.exit(main())
