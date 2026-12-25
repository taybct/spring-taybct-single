package io.github.taybct.api.system.dto;

import io.github.taybct.api.system.domain.SysUserRole;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "用户角色关系查询条件")
public class SysUserRoleFilterDTO extends SysUserRole {
}
