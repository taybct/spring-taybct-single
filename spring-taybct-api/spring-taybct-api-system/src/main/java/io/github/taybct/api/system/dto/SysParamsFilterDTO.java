package io.github.taybct.api.system.dto;

import io.github.taybct.api.system.domain.SysParams;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "系统参数查询条件")
public class SysParamsFilterDTO extends SysParams {
}
