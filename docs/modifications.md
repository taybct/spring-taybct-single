# 第三方代码修改说明（Modifications）

依据 Apache License 2.0 第 4(b) 条，本文件用于记录本项目对复制或改编的第三方开源代码所做的修改。

经核对，本项目当前未从第三方开源项目复制或改编源码文件，所有第三方组件均以 Maven 依赖方式使用（见 `THIRD-PARTY.txt`）。如后续引入复制或改编的第三方源码，请在本文件中补充登记：

- 文件路径
- 来源项目与版本
- 原始版权声明与许可证
- 具体修改内容

## 1. 证书/密钥默认值与轮换说明

本节记录脚手架分发的证书/密钥安全处理（不属于第三方代码修改）：

- 随脚手架分发的 `jwt.jks`、`rsa.jks`、`sm2.jks`、`sm3.key`、`sm4.key`（位于 `run/src/main/resources/`）均为公开默认值，其 SHA-256 指纹记录在 `_ini/keys/bundled-fingerprints.json`，仅用于本地首次启动与开发调试，禁止用于共享环境或生产。
- 首次执行 `python taybct.py init` 时，若检测到密钥仍为脚手架默认值，会自动执行 `python taybct.py keys rotate`（内部调用 `GenKeys#rotate`，默认有效期 3650 天）生成项目专属密钥，并重新加密所有 `ENC(...)` 配置、将 `sys_user` 全部用户密码重置为 `SM3(默认密码)` 再经 `SM4` 加密的密文（默认密码 `123456`，可用 `--default-password` 指定；轮换记录写入 `.taybct/keys.json`）。
- 已轮换后再次执行 `init` 不会重复轮换或重置密码；本机调试如需保留默认密钥可使用 `init --keep-keys`（`verify` 会给出警告）；也可随时执行 `python taybct.py keys status` / `python taybct.py keys rotate` 查看或重新轮换。
- 若将本项目用于生产或对外共享环境，请务必先完成密钥轮换并修改所有默认账户密码。
