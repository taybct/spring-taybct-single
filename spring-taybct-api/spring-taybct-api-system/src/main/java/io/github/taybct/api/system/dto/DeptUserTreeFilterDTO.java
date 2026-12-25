package io.github.taybct.api.system.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(description = "部门及用户树查询条件")
public class DeptUserTreeFilterDTO {

    @Schema(description = "部门名称或用户昵称")
    private String keyWord;
}
