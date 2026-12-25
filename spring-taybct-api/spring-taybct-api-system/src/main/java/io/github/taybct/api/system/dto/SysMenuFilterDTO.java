package io.github.taybct.api.system.dto;

import io.github.taybct.api.system.domain.SysMenu;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "菜单查询条件")
public class SysMenuFilterDTO extends SysMenu {
}
