package io.github.taybct.api.system.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(description = "任务调度示例请求体")
public class ScheduleDemoBodyDTO {

    private String name;

    private Integer age;

    private String sex;

    private String address;

    private List<String> hobby;

    private String birthday;

    private Boolean isMarried;
}
