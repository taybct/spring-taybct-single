package io.github.taybct.api.system.dto;

import io.github.taybct.api.system.domain.SysPermissionGroup;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "权限组查询条件")
public class SysPermissionGroupFilterDTO extends SysPermissionGroup {
}
