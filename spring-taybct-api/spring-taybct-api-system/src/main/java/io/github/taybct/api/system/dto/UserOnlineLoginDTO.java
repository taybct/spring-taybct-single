package io.github.taybct.api.system.dto;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.taybct.common.constants.LoginConstants;
import io.github.taybct.tool.core.constant.TokenConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(description = "记录在线登录的参数")
public class UserOnlineLoginDTO {

    @Schema(description = "JWT 标识")
    private String jti;

    @Schema(description = "JWT 过期时间（秒）")
    private Long exp;

    @Schema(description = "登录 IP")
    private String ip;

    @Schema(description = "用户 ID")
    @JsonProperty(TokenConstants.USER_ID_KEY)
    @JSONField(name = TokenConstants.USER_ID_KEY)
    private Long userId;

    @Schema(description = "用户名")
    @JsonProperty(TokenConstants.USER_NAME_KEY)
    @JSONField(name = TokenConstants.USER_NAME_KEY)
    private String username;

    @Schema(description = "客户端 ID")
    @JsonProperty(TokenConstants.CLIENT_ID_KEY)
    @JSONField(name = TokenConstants.CLIENT_ID_KEY)
    private String clientId;

    @Schema(description = "租户 ID")
    @JsonProperty(TokenConstants.TENANT_ID_KEY)
    @JSONField(name = TokenConstants.TENANT_ID_KEY)
    private String tenantId;

    @Schema(description = "认证方式")
    @JsonProperty(TokenConstants.AUTHENTICATION_METHOD)
    @JSONField(name = TokenConstants.AUTHENTICATION_METHOD)
    private String authMethod;

    @Schema(description = "访问令牌")
    @JsonProperty(LoginConstants.ACCESS_TOKEN)
    @JSONField(name = LoginConstants.ACCESS_TOKEN)
    private String accessToken;
}
