package io.github.taybct.api.system.dto;

import io.github.taybct.api.system.domain.SysPermission;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "权限查询条件")
public class SysPermissionFilterDTO extends SysPermission {
}
