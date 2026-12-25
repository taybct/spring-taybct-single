/*
 * Copyright (c) 2025-2026, taybct (https://github.com/taybct).
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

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
