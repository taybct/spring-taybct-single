package io.github.taybct.api.system.dto;

import io.github.taybct.api.system.domain.SysNotice;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "通知查询条件")
public class SysNoticeFilterDTO extends SysNotice {
}
