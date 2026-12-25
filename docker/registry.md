1、列出所有镜像
> curl http://127.0.0.1:5000/v2/_catalog
2、查看指定镜像都有哪些tag
> curl http://127.0.0.1:5000/v2/spring-taybct-single/run/tags/list


## Docker Registry 用户和密码配置

首次推送前在本地登录（按提示输入你自己的仓库账号密码，不要使用或提交公开示例凭据）：

```bash
docker login 127.0.0.1:5000
```

登录成功后凭据由 Docker 保存在本机 `~/.docker/config.json`，后续 `docker push` 自动使用。仓库代码中不再提供默认账号密码；如需在 CI 或 Maven `dockerfile-maven-plugin` 中使用，请通过系统环境变量 `DOCKER_REGISTRY_USERNAME` / `DOCKER_REGISTRY_PASSWORD` 注入。
