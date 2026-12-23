package io.github.taybct.api.system.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(description = "微信用户信息")
public class WechatUserCreateDTO {

    @Schema(description = "微信昵称")
    private String nickname;

    @Schema(description = "微信性别编码")
    private Integer sex;

    @Schema(description = "微信头像地址")
    private String headimgurl;

    @Schema(description = "微信用户标识")
    private String openid;
}
