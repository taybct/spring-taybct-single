package io.github.taybct.api.system.dto;

import io.github.taybct.api.system.domain.SysOauth2Client;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "OAuth2 客户端查询条件")
public class SysOauth2ClientFilterDTO extends SysOauth2Client {
}
