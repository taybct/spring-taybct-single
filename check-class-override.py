#!/usr/bin/env python3
"""
校验业务项目没有用「同包同名类」覆盖框架实现（classpath 同名遮蔽）。

只拦截两类源码：
  1. package 落在框架实现包下：
     - io.github.taybct.tool.*  （3.5.x 框架实现，spring-taybct-tool-* jar）
     - io.github.mangocrisp.*   （3.2.x 及更早的旧框架实现包）
  2. 与框架 jar 内对第三方类的补丁类同 FQCN（包名 + 类名完全一致），
     例如 com.alibaba.cloud.sentinel.feign.SentinelFeign。

不拦截脚手架与业务包：io.github.taybct.module.*、io.github.taybct.admin.*、
io.github.taybct.common.*、io.github.taybct.gateway.*、io.github.taybct.auth.*、
io.github.taybct.api.*、io.github.taybct.single.*，以及生成项目时指定的自有根包
（如 com.example.demo.*）。业务代码正常写在这些包里，不属于覆盖。

用法:
    python3 check-class-override.py [项目根目录]

退出码:
    0 = 未发现覆盖类（或当前目录是框架实现源码仓库，自动跳过）
    1 = 命中框架实现包或框架补丁类 FQCN
"""

import re
import sys
from pathlib import Path

# 框架实现 jar 的包前缀（业务项目不得在此新建任何类）
FRAMEWORK_PACKAGE_PREFIXES = (
    "io.github.taybct.tool",
    "io.github.mangocrisp",
)

# 框架 jar 内对第三方类的补丁类 FQCN（与框架同包同名同样构成遮蔽）
FRAMEWORK_PATCHED_TYPES = frozenset({
    "com.alibaba.cloud.sentinel.feign.SentinelFeign",
    "com.baomidou.mybatisplus.core.override.MybatisMapperProxy",
    "feign.BaseBuilder",
})

# 框架实现源码仓库（spring-taybct-tools）独有的模块目录，用于自动跳过
FRAMEWORK_SOURCE_MARKERS = (
    "spring-taybct-tool-core",
    "spring-taybct-tools-dependencies",
)

SKIP_DIRS = {".git", ".idea", "target", "build", ".gradle", "node_modules", "out", "bin", "dist"}
PACKAGE_RE = re.compile(r"^\s*package\s+([A-Za-z_][\w.]*)\s*;", re.MULTILINE)


def is_framework_package(pkg: str) -> bool:
    return any(pkg == fp or pkg.startswith(fp + ".") for fp in FRAMEWORK_PACKAGE_PREFIXES)


def is_framework_source(root: Path) -> bool:
    return any((root / marker).is_dir() for marker in FRAMEWORK_SOURCE_MARKERS)


def main() -> int:
    root = Path(sys.argv[1]).resolve() if len(sys.argv) > 1 else Path(__file__).resolve().parent
    if not root.is_dir():
        print(f"[ERROR] 目录不存在: {root}")
        return 1

    if is_framework_source(root):
        print(f"[SKIP] {root} 是框架实现源码仓库（含 spring-taybct-tool-* 模块），不适用覆盖类检查")
        return 0

    hits = []
    for p in root.rglob("*.java"):
        if any(part in SKIP_DIRS for part in p.parts):
            continue
        try:
            text = p.read_text(encoding="utf-8", errors="ignore")
        except OSError:
            continue
        m = PACKAGE_RE.search(text)
        if not m:
            continue
        pkg = m.group(1)
        fqcn = f"{pkg}.{p.stem}"
        if is_framework_package(pkg):
            hits.append((p.relative_to(root), pkg, "framework-package"))
        elif fqcn in FRAMEWORK_PATCHED_TYPES:
            hits.append((p.relative_to(root), pkg, "framework-patched-fqcn"))

    if not hits:
        print(f"[OK] 未发现覆盖框架实现的同包同名类（root={root}）")
        return 0

    print(f"[FAIL] 发现 {len(hits)} 个覆盖框架实现的源文件:")
    for rel, pkg, kind in sorted(hits):
        why = "框架实现包" if kind == "framework-package" else "与框架补丁类同 FQCN"
        print(f"  {rel}  (package {pkg}, {why})")
    print()
    print("框架不支持同包同名类覆盖（classpath 同名遮蔽）：升级后官方修复与安全补丁会被静默绕过。")
    print("注意：约束只针对框架实现包 io.github.taybct.tool.* / io.github.mangocrisp.*；")
    print("业务代码可继续写在 io.github.taybct.module.*、io.github.taybct.admin.* 等脚手架业务包或自己的根包下。")
    print("请改为：① 使用框架扩展点注册自己的 Bean；② 向框架仓库提 Issue / PR 修复；")
    print("③ 临时绕行请放在自己的业务包下，并在 _ini/patches/ 留档。")
    return 1


if __name__ == "__main__":
    sys.exit(main())
