package io.github.taybct.api.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "任务调度示例查询参数")
public class ScheduleDemoQueryDTO {

    private String param1;

    private String param2;
}
