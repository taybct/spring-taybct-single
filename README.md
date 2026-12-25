# Spring TayBct Single

[![License](https://img.shields.io/badge/license-Apache--2.0-blue.svg)](./LICENSE)
[![GitHub stars](https://img.shields.io/github/stars/taybct/spring-taybct-single?color=fa6470&style=flat)](https://github.com/taybct/spring-taybct-single/stargazers)
[![GitHub forks](https://img.shields.io/github/forks/taybct/spring-taybct-single?style=flat)](https://github.com/taybct/spring-taybct-single/network/members)

## 介绍
Spring TayBct Single 是一个 Spring 业务组件基础集成的基础业务（多模块单体架构），对一些常用的系统管理，
用户体系等基础功能做了基础的常用的简易的集成，并且提供一些业务开发过程中常用的功能模块集成，开箱即用。

## 软件架构

- 基于 spring boot 开发，版本和 spring boot 大版本基本同步，例如 spring-taybct 3.5.x -> spring-boot 3.5.x
- 适配一些 spring 相关的基础组件的简单基础集成
- 系统管理等一些基础通用业务模块的基础简易集成
- 本项目是单体架构，后续可以使用 `Spring Cloud Gateway` + `dubbo` 变成 [微服务](/taybct/spring-taybct-cloud)

![framework](https://mangocrisp.github.io/assets/images/taybct/readme/framework.png)
构架图

## 演示

![monitor-application-list.png](https://mangocrisp.github.io/assets/images/taybct/readme/monitor-application-list.png)
应用列表

![api-doc.png](https://mangocrisp.github.io/assets/images/taybct/readme/api-doc.png)
接口文档

![swagger-ui.png](https://mangocrisp.github.io/assets/images/taybct/readme/swagger-ui.png)
接口文档

![nacos-serve-list.png](https://mangocrisp.github.io/assets/images/taybct/readme/nacos-serve-list.png)
Nacos 服务列表

![druid-view.png](https://mangocrisp.github.io/assets/images/taybct/readme/druid-view.png)
Druid 数据库监控

![e-r.png](https://mangocrisp.github.io/assets/images/taybct/readme/E-R.png)
![user-role-perm.png](https://mangocrisp.github.io/assets/images/taybct/readme/user-role-perm.png)
基于用户角色权限管理

![onlyoffice-page.png](https://mangocrisp.github.io/assets/images/taybct/readme/onlyoffice-page.png)
OnlyOffice 文档编辑器

![scheduling.png](https://mangocrisp.github.io/assets/images/taybct/readme/scheduling.png)
分布式任务调度

![logic-flow-design.png](https://mangocrisp.github.io/assets/images/taybct/readme/logic-flow-design.png)
流程设计

![form-create.png](https://mangocrisp.github.io/assets/images/taybct/readme/form-create.png)
动态表单

## 示例

- 前端示例：[vue-pure-admin（spring-taybct 分支）](https://gitee.com/mangocrisp/vue-pure-admin/tree/spring-taybct/)（纯前端项目，拉取后本地启动）

> 本项目为纯后端项目，以上展示的前端界面是 [vue-pure-admin（Mango Crisp）](https://github.com/mangocrisp/vue-pure-admin) 基于本项目
> 和 [vue-pure-admin](https://github.com/pure-admin/vue-pure-admin) 开发的前端示例项目

## JavaDoc 接口文档

<a href="https://mangocrisp.github.io/javadoc/spring-taybct-tools-doc/index.html" target="_blank">spring-taybct-tools 接口文档</a>

<a href="https://mangocrisp.github.io/javadoc/spring-taybct-cloud-doc/index.html" target="_blank">spring-taybct-cloud 接口文档</a>

### 仓库模板

直接使用本仓库模板创建仓库即可

### 本地创建

[5 分钟 Quickstart](https://mangocrisp.github.io/code/taybct/3.5.x/get-started/quickstart.html) ｜ [快速开始](https://mangocrisp.github.io/code/taybct/3.5.x/get-started/)

### Fork 本仓库

为了方便后续的更新和维护，你可以 Fork 本仓库到你自己的代码仓库

## 使用说明

1.  是运行的代码
2. **启动 VM 参数**

```bash
-Dmaven.wagon.http.ssl.insecure=true
-Dmaven.wagon.http.ssl.allowall=true
--add-opens
java.base/java.lang=ALL-UNNAMED
--add-opens
java.base/java.util=ALL-UNNAMED
--add-opens
java.base/java.nio=ALL-UNNAMED
--add-opens
java.base/sun.nio.ch=ALL-UNNAMED
--add-opens
java.base/java.lang.reflect=ALL-UNNAMED
# 基础内存设置
-Xms8g -Xmx8g
-XX:MaxMetaspaceSize=512m
# 使用ZGC
-XX:+UseZGC
-XX:MaxGCPauseMillis=150
# 解决CodeCache问题
-XX:ReservedCodeCacheSize=256m
-XX:+UseCodeCacheFlushing
# 日志与诊断
-Xlog:gc*,gc+age=trace,safepoint:file=ac/gc.log:time,uptime,level,tags:filecount=10,filesize=10M
-XX:+HeapDumpOnOutOfMemoryError
-XX:HeapDumpPath=./java_pid%p.hprof
-XX:NativeMemoryTracking=detail
```

> JVM 参数根据实际情况调整

### 本地开发 CLI（init / run / verify / doctor / upgrade / handover）

前提：已安装 JDK 21、Maven（或项目自带 gradlew）、Python 3.9+ 与 Docker Desktop。

```bash
python taybct.py init            # 启动 docker-compose 中间件（PostgreSQL / Redis）+ 初始化数据库（端口被占用时自动换端口启动）
python taybct.py run             # 构建并后台启动 run 模块（自动解包 + 平坦 classpath 启动）
python taybct.py run --stop      # 停止 run 启动的进程
python taybct.py verify          # 提交前校验（规约 / 同包同名 / 版本一致 / compose 与兼容矩阵 / 证书密钥）
python taybct.py doctor          # 只读体检（环境 / 规约 / 中间件 / 端口 / 密钥；--deep 探测连通性，--json 机器可读）
python taybct.py upgrade --to 3.5.8 --dry-run  # 升级框架版本预演（去掉 --dry-run 应用；修改前自动备份到 .taybct/backup/）
python taybct.py handover        # 生成交付说明 HANDOVER.md（--zip 同时打包报告与 handover.json）
python taybct.py keys status     # 查看证书/密钥是否仍为脚手架公开默认值
python taybct.py keys rotate     # 重新生成项目专属证书/密钥并重置 sys_user 密码
python taybct.py images save     # 导出中间件镜像为离线 tar（默认 .taybct/images/，不入库）
python taybct.py images load     # 导入离线镜像 tar
```

- 体检 / 升级 / 交付：`doctor` 只读检查环境、规约、中间件容器与端口占用、证书密钥并给出修复建议（`--deep` 额外探测运行中的 Nacos / PostgreSQL / Redis，`--strict` 把 WARN 视为失败）；`upgrade --to <x.y.z>` 升级当前版本线内的框架版本（同步 pom / gradle 版本与 spec 元数据、输出目标版本 migrations / manualConfirm，修改前备份到 `.taybct/backup/`，breaking 或降级需 `--force`）；`handover` 生成不含密钥明文的交付说明 `HANDOVER.md`（`--zip` 打包报告与 `handover.json`）。

- `init` 读取 `spec/framework-spec.json` 与 `docker-compose.yml`；默认数据库为 PostgreSQL（库 `taybct`，`postgres / password`），首次会导入 `_ini/pgsql/taybct.sql`。
- 端口冲突自动重映射：中间件默认宿主机端口（PostgreSQL 5432、Redis 6379、RabbitMQ 5672/15672、Elasticsearch 9200、Logstash 9600、RustFS 19000/19001）被本机其他服务占用时，`init` 不再复用未知服务，而是改用空闲宿主机端口启动容器，映射写入 `.taybct/ports.json`，后续 `init`/`run` 自动沿用。`application-datasource.yml` 中 PostgreSQL 的 `ENC(...)` URL 端口会同步重新加密，Logstash JDBC 地址同步调整，`run` 自动注入 Redis/MQ/ES/RustFS 端口参数；也可手动用 `TAYBCT_POSTGRES_PORT`、`TAYBCT_REDIS_PORT` 等环境变量覆盖 compose 宿主机端口。
- `run` 会自动用 `java -Djarmode=tools` 解包 jar 并以平坦 classpath 启动，规避 single 用 `java -jar` 时的 bootstrap 加载与 bcprov 验签问题；默认端口 `9102`。
- 选装中间件（`init --with`，逗号分隔）：`mq`（RabbitMQ；`init` 会自动下载并安装启用 `rabbitmq_delayed_message_exchange` 延迟消息插件，插件缓存于 `.taybct/rabbitmq/`，容器重建后再次 `init` 自动补装，离线可用 `TAYBCT_RABBITMQ_PLUGIN_URL` 指定下载地址或手动放入缓存）、`es`（Elasticsearch 8 单节点、本地关闭安全认证，`http://127.0.0.1:9200`）、`logstash` / `elk`（Elasticsearch + Logstash，同步数据库 `api_log` 表到 `taybct_api_log` 索引）、`rustfs`（RustFS 对象存储，S3 兼容，替代 MinIO；S3 `http://127.0.0.1:19000`，控制台 `http://127.0.0.1:19001`）。例如 `python taybct.py init --with elk,rustfs`。
- ELK 日志检索：Logstash 管道与索引模板在 `_ini/logstash/`（说明见 `_ini/logstash/README.md`），对应 `spring-taybct-admin-log` 的 `io.github.taybct.admin.log.es`（`ESApiLog` / 索引 `taybct_api_log`）。single 默认同步 PostgreSQL 的 `api_log` 表（`api-log-pg.conf`，`application-es.yml` 已指向本地 `http://127.0.0.1:9200`）；切 SQLite 时用 `TAYBCT_LOGSTASH_PIPELINE=api-log-sqlite.conf`。启用 `apiLog/es/page` 检索需把 `spring-taybct-admin-log` 的 `spring-boot-starter-data-elasticsearch` 从 `provided/optional` 改为运行期依赖。
- RustFS：`run/src/main/resources/application-file.yml` 已预置 `taybct.file.rustfs`（url `http://127.0.0.1:19000`、access-key `taybct`、secret-key `dGF5YmN0Cg==`、bucket `taybct`）；把 `taybct.file.type` 改为 `rustfs` 即启用（首次上传自动建桶）。
- 日志：`logs/run/<模块>.log`；运行状态记录在 `.taybct/run.json`。
- 证书/密钥（首次 `init` 自动轮换）：脚手架随附的 `jwt.jks` / `rsa.jks` / `sm2.jks` / `sm3.key` / `sm4.key`（位于 `run/src/main/resources`）是公开默认值，任何人可解密或伪造。首次 `init` 检测到仍命中 `_ini/keys/bundled-fingerprints.json` 指纹时，会自动调用 `GenKeys#rotate`（`run/src/test/java/.../GenKeys.java`）生成项目专属证书/密钥（有效期默认 3650 天；首次需构建测试代码，约 1 分钟），并同步：用新 `sm4.key` 重新加密配置中的 `ENC(...)` 密文（如 `run/src/main/resources/application-datasource.yml`）；将 `sys_user` 全部用户密码重置为 `SM3(默认密码)` 再用 `SM4` 加密（默认密码 `123456`，可用 `--default-password` 指定），更新 ``_ini/pgsql/taybct.sql`` 及已初始化的本地 PostgreSQL 库。已轮换过的项目再次 `init` 不会重置密码；`--keep-keys` 可显式跳过（不推荐）；手动重轮换 `python taybct.py keys rotate [--default-password 新密码] [--skip-db]`，查看状态 `python taybct.py keys status`；`verify` 对仍使用默认密钥给出 `[WARN]`。`123456` 仅用于本地首次登录，请登录后及时修改。

**镜像下载慢 / 内网离线**

- 镜像已在本地时 `init` 直接复用，不会联网；缺失时按 `--registry` / 环境变量 `TAYBCT_IMAGE_REGISTRY` → Docker 已配置的镜像加速 → `registry-1.docker.io` 直连的顺序依次尝试，拉取后自动打标为标准镜像名（单源默认 300 秒超时，`--pull-timeout` 可调），全部失败会列出缺失镜像与处理方式。
- 指定镜像加速或私有仓库：`python taybct.py init --registry docker.m.daocloud.io`（或 `export TAYBCT_IMAGE_REGISTRY=host1,host2`，优先于默认源）。
- 离线/内网：在可联网机器执行 `python taybct.py images save`，把 `.taybct/images/*.tar` 拷到目标机项目根的同名目录，执行 `python taybct.py images load` 后再 `python taybct.py init --no-pull`（`--no-pull` 缺镜像直接报错，不联网）。
- 镜像 tar 含平台架构信息且体积较大，属于本机产物：已在 `.gitignore` 与 archetype 排除项中，不要提交进仓库或打进模板。

## 参与贡献

1. Fork 本仓库
2. 新建 Feat_xxx 分支
3. 提交代码
4. 新建 Pull Request
5. 请不要用「同包同名类」覆盖框架代码（classpath 同名遮蔽）：在业务项目里新建与框架 jar 内类**同 FQCN**的类（如框架实现包 `io.github.taybct.tool.*`、旧版 `io.github.mangocrisp.*` 下的类）会覆盖类优先加载，让框架升级静默失效（官方 BUG 修复与安全补丁被绕过），也会让问题定位和升级 diff 变得困难。注意约束只针对框架实现包：业务代码写在脚手架业务包（`io.github.taybct.module.*`、`io.github.taybct.admin.*` 等）或自己的根包下不受影响。遇到框架 BUG 或需要定制时：
   - 行为替换：优先使用框架扩展点（接口 + 默认实现、`@ConditionalOnMissingBean`、配置项），在自己的业务包下注册 Bean；
   - 框架缺陷或缺少扩展点：提 Issue / PR 修复本仓库（附最小复现），修复随版本发布，所有使用者受益；
   - 临时绕行：在自己的业务包下继承/组合框架类，并记录到 `_ini/patches/`，升级时重新核对，不要复制框架类到 `io.github.taybct.tool.*` 等框架实现包下。

> 本项目是基于 [Spring Taybct](../../../spring-taybct) 开发的多模块单体架构业务项目，如果你的业务希望在微服务和单体架构下都能运行，可以去这里看看

## 免责声明

本项目所有依赖包都是互联网能找到的，不能保证没有漏洞，源码也不能百分百保证没有 
BUG，谁都不能保证，所以，如果用于生产环境，出现了什么问题，本项目方不负任何责任，但是可以提供友情技术帮助和支持，你可以在项目的 
Issues 提出你的问题

## 许可证

本项目基于 [Apache License 2.0](./LICENSE) 开源。
再分发时请保留 `LICENSE` 和 `NOTICE` 文件，第三方代码修改说明见 `docs/modifications.md`。