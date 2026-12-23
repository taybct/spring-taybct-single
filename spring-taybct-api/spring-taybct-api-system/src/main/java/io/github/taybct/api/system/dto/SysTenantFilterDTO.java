package io.github.taybct.api.system.dto;

import io.github.taybct.api.system.domain.SysTenant;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "租户查询条件")
public class SysTenantFilterDTO extends SysTenant {
}
