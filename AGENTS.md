# AGENTS.md — Spring TayBct Single 开发规约（AI 必读）

> 本文件位于项目根目录，面向在本项目中工作的 AI 编码助手与开发者。
> 动手写代码前先读完本文件；它与 `llms.txt`、`README.md`、`docs/` 一起构成本项目的开发约束。
> 规则优先级：本文件 > 项目内其他文档 > 框架文档站。

## 1. 项目身份

- 本项目是基于 **Spring TayBct Single** 的多模块单体项目（Spring Boot 3.5.x / JDK 21），启动入口为 `run` 模块，默认端口 `9102`。
- 构建方式：**Maven 与 Gradle 双构建**（根 `pom.xml`、`build.gradle`、`settings.gradle`、`gradle.properties`），两者必须保持一致。
- 框架实现（L1）来自中央仓库的 `io.github.taybct:*` 依赖，不在本仓库源码内，只可消费、不可修改。
- 项目使用的**框架版本**以根 `pom.xml` 的 `spring-taybct-tools.version`（Gradle 侧为 `gradle.properties` 的 `taybct-project.spring-taybct-tools.version`）为唯一来源；依赖版本由 `spring-taybct-tools-dependencies`（BOM）统一管理。
- **机器可读规约随项目位于 `spec/`**：`spec/framework-spec.json`（分层、目录规约、必须继承的基类、禁令与扩展点）、`spec/compatibility-matrix.yaml`（JDK/Boot/Cloud 基线与中间件 `local-dev` / `production` 版本要求）、`spec/changelog.json`（版本变更、迁移、运维交接项与人工确认项）。升级前先读目标版本条目。
- 运行范围：**仅限本地开发态**。生产部署由运维人员负责，AI 不接触、不操作生产环境。

## 2. 三层结构与修改边界

| 层 | 内容 | 允许怎么改 |
|---|---|---|
| L1 框架实现 | `spring-taybct-tools` 的 starter 与 BOM（以 Maven 依赖引入） | 只读。禁止修改、禁止复制源码进本项目、禁止在框架实现包 `io.github.taybct.tool.*` / `io.github.mangocrisp.*` 下新增类（脚手架业务包 `io.github.taybct.module.*`、`io.github.taybct.admin.*` 等可正常写业务代码） |
| L2 脚手架 | 根 `pom.xml`、`build.gradle`、`settings.gradle`、`gradle.properties`、配置模板（`run/src/main/resources` 下 `application.yml` / `application-*.yml`）、`Dockerfile`、`docker/` 与 `docker-*.sh`、`_ini/`、`spec/`、`check-*.py`、`taybct.py`、`docker-compose.yml`、`shell/`、本文件、`llms.txt` | 默认不改。确需调整（如端口、数据源、打包配置）必须先说明理由，并同步 Maven 与 Gradle 两侧以及相关文档 |
| L3 业务代码 | `*-modules/**`、`*-admin/**` 及 `run/**` 下的项目自有包 | **AI 只在这里新增和修改代码**。包路径放在项目自有根包下（生成时 `-Dpackage` 指定，默认 `io.github.taybct`，与脚手架业务包 `io.github.taybct.module.*` / `io.github.taybct.admin.*` 一致；新业务模块建议用独立子包） |

`*-api/**`、`*-common/**`、`*-auth/**` 属于项目骨架/基础设施模块，修改前先说明必要性，不要擅自改动接口契约与安全配置。`run` 模块同时承担启动装配（配置、安全、缓存、全局异常等），只改业务需要的部分，不要破坏启动链路。

## 3. 允许做的事

- 在 L3 的业务包下新增 Controller、Service、Mapper、Domain、DTO、枚举、校验器、定时任务等。
- 沿用项目现有的统一返回体、分页、异常处理、权限注解、审计日志、租户上下文写法，**不要另造一套**。
- 数据库访问通过 MyBatis-Plus Mapper / 既有数据源完成；表结构变更先更新本地初始化 SQL（`_ini/` 下对应目录）并在本地库执行。
- 配置优先使用 `run/src/main/resources` 下现有 `application*.yml`（按 profile 启用）；敏感值（数据库密码、Redis 密码、对象存储密钥、Docker 仓库凭据）只允许来自环境变量或现有加密配置，禁止硬编码进仓库。
- 本地验证：先执行 `python taybct.py init` 用 Docker 拉起 `docker-compose.yml` 中的中间件（PostgreSQL、Redis；选装 `--with mq,es,logstash/elk,rustfs`，详见 README 与 `_ini/logstash/README.md`），再执行 `python taybct.py run` 本地构建并后台启动 `run` 模块（`--stop` 停止）。镜像已在本地时直接复用；缺失时自动多源拉取回退，可用 `--registry <域名>` 或环境变量 `TAYBCT_IMAGE_REGISTRY` 指定镜像源；离线/内网环境用 `python taybct.py images save` / `images load` 配合 `init --no-pull`。宿主机端口被其他服务占用时 `init` 会自动改用空闲端口启动容器（映射写入 `.taybct/ports.json`，不再复用未知服务），并同步改写 single 数据源 ENC 端口与 `run` 启动参数。
- 证书/密钥安全：脚手架随附的 `jwt.jks` / `rsa.jks` / `sm2.jks` / `sm3.key` / `sm4.key`（`run/src/main/resources`）是公开默认值，任何人可解密或伪造。首次 `python taybct.py init` 会自动调用 `GenKeys#rotate` 轮换为项目专属密钥（需要 Maven 或项目 Gradle Wrapper），并用新密钥重新加密配置中的 `ENC(...)`、把 `sys_user` 全部用户密码重置为 `123456`（先 SM3 摘要再 SM4 加密，`--default-password` 可改；已初始化的本地 PostgreSQL 同步更新）。已轮换项目再次 `init` 不会重置密码；`--keep-keys` 仅限本机临时调试（`verify` 会警告）；查看/手动轮换用 `python taybct.py keys status` / `keys rotate`；不要将默认密码 `123456` 用于共享或生产。
- 提交前运行根目录校验，均须通过：
  - `python taybct.py verify`（规约文件 + 两个检查脚本 + compose 与兼容矩阵一致性 + 证书密钥是否已轮换）
  - 或单独运行 `python check-class-override.py`、`python check-version-sync.py`
- 排障、升级与交付：`python taybct.py doctor [--deep] [--json]`（只读体检，按 PASS/WARN/FAIL/SKIP 给出修复建议）；`python taybct.py upgrade --to <x.y.z> --dry-run` 预演、去掉 `--dry-run` 应用（同步 pom / gradle 版本与 spec 元数据，修改前备份到 `.taybct/backup/`，breaking / 降级需 `--force`）；`python taybct.py handover [--zip]` 生成交付说明 `HANDOVER.md`（不含密钥明文）。

## 4. 严格禁止

- **禁止用同包同名类覆盖框架代码**：不得在框架实现包 `io.github.taybct.tool.*`、`io.github.mangocrisp.*` 下创建任何类或接口，也不得创建与框架 jar 内类同 FQCN 的类（含框架对第三方类的补丁类）。classpath 同名遮蔽会让框架升级和官方安全修复被静默绕过。约束只针对框架实现包，不是整个 `io.github.taybct.*`：脚手架业务包（`io.github.taybct.module.*`、`io.github.taybct.admin.*`、`io.github.taybct.common.*` 等）、`io.github.taybct.single.*` 以及生成时指定的自有根包（如 `com.example.demo.*`）都可以正常新增业务类。
- **禁止新增或升级第三方依赖版本**：所有依赖版本由 `spring-taybct-tools-dependencies` BOM 管理。不要在模块 `pom.xml` / `build.gradle` 中写死版本号，不要往根 `pom.xml` 增加版本属性（根 pom 只保留 Java、Spring Boot、框架版本与构建插件版本）；需要新依赖时先走框架侧评估与 BOM 发布。
- **禁止改动/删除 `check-class-override.py`、`check-version-sync.py`、`taybct.py`**，也禁止绕过它们的失败结果提交。
- **禁止任何部署与生产动作**：不 ssh 登录服务器、不连接生产数据库或生产 Redis/MQ、不执行生产 DDL/DML、不修改生产配置、不安装生产环境 SDK、不执行生产镜像推送/发布。可以本地打包和本地运行看效果，交付由运维人员处理。
- **禁止提交任何密钥、口令、私钥、token、`.env` 真实值**（包括 `docker login` 口令、`DOCKER_REGISTRY_*` 取值）；脚手架随附的默认证书/密钥属于公开值，禁止用于共享环境或生产，也不要把 init 生成的项目专属密钥提交到公共仓库。
- **禁止引入第二套构建工具或改变多模块结构**，禁止把整个模块复制改名来"重写"框架能力。
- 禁止把业务包建在 `io.github.taybct.tool.*` / `io.github.mangocrisp.*` 下，禁止自建与框架同 FQCN 的 starter / 自动配置。

## 5. 新增业务功能的标准流程

1. 读本文件与 `README.md`，在 `*-modules` / `*-admin` / `run` 下找到最接近的现有 CRUD 或接口作为参照。
2. 明确需求落在哪个业务模块、是否需要新增表或配置项；不改 L1、不复制框架类。
3. 在项目自有包下编写 L3 代码，复用现有注解、返回体、权限与异常体系。
4. 本地构建与启动：首次先 `python taybct.py init` 初始化中间件；`python taybct.py run` 会构建并后台启动 `run` 模块（默认端口 `9102`，`--stop` 停止），验证接口与页面效果。也可手工 `mvn -B clean package` 或 `./gradlew build`（Windows 用 `gradlew.bat`）确保双构建都能过。
5. 提交前运行 `python taybct.py verify`（含 `check-class-override.py`、`check-version-sync.py` 与规约/compose 校验），通过后再提交。
6. 涉及框架缺陷或缺少扩展点时，不要在本项目里改框架包；向框架仓库提 Issue / PR（附最小复现）。

## 6. 定制与扩展点

- 行为替换优先用框架扩展点：接口 + 默认实现、`@ConditionalOnMissingBean`、配置项开关、SPI、事件监听器等，并在**自己的业务包**下注册 Bean。
- 临时绕行只能放在自己的业务包下继承/组合框架类，并在 `_ini/patches/` 记录原因与升级时需要复核的点；升级后必须重新核对，禁止把绕行代码复制到框架包路径下。
- 禁止修改 `spring-taybct-tools` 依赖 jar 内容或使用 shaded / 本地改名 jar 规避版本约束。

## 7. 依赖与升级

- 升级框架版本只改根 `pom.xml` 的 `spring-taybct-tools.version` 与 `gradle.properties` 的 `taybct-project.spring-taybct-tools.version`（以及版本管理所要求的同步项），然后运行 `python check-version-sync.py`。
- 升级前阅读 `spec/changelog.json` 对应版本条目（breaking / migrations / manualConfirm）与 `spec/compatibility-matrix.yaml`（JDK、Spring Boot 与中间件要求），再看文档站发布说明；升级后重新本地构建、启动验证，不要凭记忆改版本。
- 不要自行复制/内联框架源码来"固定旧行为"；遇到破坏性变更按发布说明调整业务代码或配置。

## 8. 构建与运行速查

```bash
# 初始化本地环境（Docker 起中间件 + 初始化 PostgreSQL 数据库）
python taybct.py init

# 本地构建并后台启动（--stop 停止；--no-build 跳过构建）
python taybct.py run

# 提交前校验（规约 + 两个检查脚本 + compose 与兼容矩阵一致性 + 证书密钥）
python taybct.py verify

# 体检与排障（只读；--deep 探测运行中中间件连通性；--strict 把 WARN 视为失败；--json 机器可读）
python taybct.py doctor
python taybct.py doctor --deep

# 升级框架版本（先预演；去掉 --dry-run 应用；breaking / 降级需 --force；修改前自动备份到 .taybct/backup/）
python taybct.py upgrade --to 3.5.8 --dry-run
python taybct.py upgrade --to 3.5.8

# 生成交付说明 HANDOVER.md（--zip 同时打包报告与 handover.json；--json 机器可读）
python taybct.py handover
python taybct.py handover --zip

# 证书/密钥：查看状态 / 手动重新轮换（init 首次自动轮换；会重置 sys_user 密码为 123456）
python taybct.py keys status
python taybct.py keys rotate
python taybct.py keys rotate --default-password 新密码 --skip-db

# 离线镜像包（镜像下载慢 / 内网环境；tar 存于 .taybct/images/，不入库）
python taybct.py images save
python taybct.py images load
python taybct.py init --no-pull

# 手工构建（任选其一，改动后建议两者都验证）
mvn -B clean package
./gradlew build
```

- 本地启动依赖：PostgreSQL、Redis；RabbitMQ（`init --with mq` 会自动下载并启用 `rabbitmq_delayed_message_exchange` 延迟消息插件，插件缓存于 `.taybct/rabbitmq/`，容器重建后重新 `init` 自动补装）、Elasticsearch/Logstash（`api_log` → `taybct_api_log`）、RustFS（替代 MinIO）、Sentinel 等按所启用配置准备（`application-es.yml` / `application-file.yml`）。
- 镜像拉取：`init` 缺失镜像时按 `--registry` / `TAYBCT_IMAGE_REGISTRY` → Docker 已配置镜像加速 → `registry-1.docker.io` 直连依次尝试；全部失败按提示切换镜像源或改用 `images save/load` 离线包。不要把镜像 tar 提交进仓库或打进 archetype。
- 证书/密钥：默认随脚手架分发，首次 `init` 自动轮换（调用 `GenKeys#rotate`，Maven `mvn -pl run -am test -DskipTests=false -Dtest=GenKeys#rotate` 或 Gradle 同名任务）；轮换后同步重新加密 `ENC(...)` 配置（如 `application-datasource.yml`）并更新 `_ini/pgsql/taybct.sql` 与已初始化 PostgreSQL 中全部 `sys_user` 密码为 `SM3(123456)` + `SM4`。默认密码 `123456` 仅用于本地首次登录，请登录后修改。
- 端口冲突：默认宿主机端口被占用时 `init` 自动换空闲端口启动容器并记录 `.taybct/ports.json`（重复 `init` 自动沿用，默认端口空闲后回到默认端口并更新配置）；middleware 端口可用 `TAYBCT_*_PORT` 环境变量覆盖 compose 映射。
- 配置位于 `run/src/main/resources`（`application.yml`、`application-*.yml`），不依赖 Nacos 注册中心；启动参数与 profile 说明见 `README.md`。
- 项目文档站：<https://mangocrisp.github.io/code/taybct/>；本地说明见 `README.md`、`docs/`。
