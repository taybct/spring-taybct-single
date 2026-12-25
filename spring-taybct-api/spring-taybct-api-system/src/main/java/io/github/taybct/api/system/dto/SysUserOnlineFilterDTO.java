package io.github.taybct.api.system.dto;

import io.github.taybct.api.system.domain.SysUserOnline;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "在线用户查询条件")
public class SysUserOnlineFilterDTO extends SysUserOnline {
}
