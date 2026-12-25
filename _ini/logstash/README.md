# Logstash：api_log 同步到 Elasticsearch（日志检索预案）

对应 cloud / single 的 `spring-taybct-admin-log` 模块 ES 预案（`io.github.taybct.admin.log.es`）：
数据库 `api_log` 表由 Logstash JDBC 插件增量同步到 Elasticsearch 索引 `taybct_api_log`，`ESApiLog` 的 `@Document(indexName = "taybct_api_log")` 与之一一对应。

## 启动

```bash
python taybct.py init --with elk        # Elasticsearch + Logstash
# 或分开：python taybct.py init --with es      （仅 ES，用 Kibana/DevTools 验证）
```

`init --with elk` 会自动：
1. 拉起 `elasticsearch`（单节点、本地关闭安全认证，`http://127.0.0.1:9200`）；
2. 下载 JDBC 驱动到 `.taybct/jdbc/`（`postgresql-42.7.8.jar`、`sqlite-jdbc-3.49.1.0.jar`，不入库、不随 archetype 分发）；
3. 把 `taybct_api_log.json` 索引模板 PUT 到 ES；
4. 拉起 `logstash` 并按默认 pipeline 运行（`http://127.0.0.1:9600` 为 Logstash Monitoring API）。

## 数据源

| 脚手架 | 默认数据源 | 默认 pipeline | 说明 |
|---|---|---|---|
| cloud | SQLite（`_ini/sqlite/taybct.db`，`taybct-datasource.yml` 的 `primary: sqlite3`） | `api-log-sqlite.conf` | 挂载 `./_ini:/usr/share/logstash/data/ini:ro` |
| single | PostgreSQL（`jdbc:postgresql://host.docker.internal:5432/taybct`） | `api-log-pg.conf` | 跨容器访问宿主 5432（`extra_hosts` 已配置）；PG 在 compose 网络内时改为 `jdbc:postgresql://postgres:5432/taybct` |

切换数据源 / pipeline（环境变量在 compose 解析时生效）：

```bash
# cloud 切 PostgreSQL（先把 Nacos taybct-datasource.yml 的 primary 改为 pgsql-db）
export TAYBCT_LOGSTASH_PIPELINE=api-log-pg.conf
export TAYBCT_LOGSTASH_JDBC_URL=jdbc:postgresql://host.docker.internal:5432/taybct
export TAYBCT_LOGSTASH_JDBC_DRIVER_CLASS=org.postgresql.Driver
export TAYBCT_LOGSTASH_JDBC_DRIVER_LIBRARY=/usr/share/logstash/vendor/jdbc/postgresql-42.7.8.jar
export TAYBCT_LOGSTASH_JDBC_USER=postgres
export TAYBCT_LOGSTASH_JDBC_PASSWORD=password
python taybct.py init --with elk
```

## 同步规则

- 增量方式：`tracking_column = id`（`api_log.id` 雪花主键，单调递增），`WHERE id > :sql_last_value ORDER BY id ASC`；进度文件 `/usr/share/logstash/data/api_log_last_id.txt`（容器内，容器重建后从 0 重新同步，`document_id => "%{id}"` 幂等覆盖）。
- 调度：`schedule => "* * * * *"`（每分钟一次），本地开发按需改成更短间隔请改 pipeline。
- 字段映射：`type` 业务类型 → `method_type`，其余字段与 `ESApiLog` 一致；`create_time` / `update_time` 统一输出为 `yyyy-MM-dd HH:mm:ss.SSS`；`document_id => "%{id}"` 支持重复消费幂等覆盖。
- 索引模板 `taybct_api_log.json` 由 `init --with es|elk` 自动 PUT 到 `/_index_template/taybct_api_log`；也可手工执行：
  `curl -XPUT http://127.0.0.1:9200/_index_template/taybct_api_log -H "Content-Type: application/json" --data-binary @_ini/logstash/taybct_api_log.json`

## 验证

```bash
curl "http://127.0.0.1:9200/_index_template/taybct_api_log"
curl "http://127.0.0.1:9200/taybct_api_log/_search?pretty"
docker logs taybct-cloud-logstash   # 或 taybct-single-logstash
```

## 启用 ES 检索接口

`spring-taybct-admin-log` 的 `spring-boot-starter-data-elasticsearch` 为 `provided/optional`（按需启用）。启用 `apiLog/es/page` 检索时，需在 `spring-taybct-admin/spring-taybct-admin-log` 的 `pom.xml` 中去掉该依赖的 `<optional>true</optional>` / `<scope>provided</scope>`（Gradle 将 `compileOnly` 改为 `implementation`），并确认 `taybct-es.yml` / `application-es.yml` 中 `spring.elasticsearch.uris` 指向本地 ES（默认 `http://127.0.0.1:9200`，本地 compose 已关闭安全认证）。
