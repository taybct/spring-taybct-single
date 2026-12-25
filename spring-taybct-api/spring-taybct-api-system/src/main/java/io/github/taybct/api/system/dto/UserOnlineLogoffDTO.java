package io.github.taybct.api.system.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(description = "注销在线登录的参数")
public class UserOnlineLogoffDTO {

    @Schema(description = "JWT 标识")
    private String jti;

    @Schema(description = "JWT 过期时间（秒）")
    private Long exp;
}
