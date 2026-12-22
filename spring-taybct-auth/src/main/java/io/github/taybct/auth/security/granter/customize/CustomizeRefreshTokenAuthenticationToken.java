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

package io.github.taybct.auth.security.granter.customize;

import cn.hutool.core.util.StrUtil;
import lombok.Getter;

import java.io.Serial;
import java.util.HashSet;
import java.util.Set;

/**
 * 自定义的刷新 token
 *
 * @author xijieyin <br> 2023/3/2 下午7:38
 */
public class CustomizeRefreshTokenAuthenticationToken extends CustomizeAuthenticationToken {
    @Serial
    private static final long serialVersionUID = -3367688481635584785L;
    @Getter
    private final String refreshToken;
    @Getter
    private final Set<String> scopes;

    public CustomizeRefreshTokenAuthenticationToken(CustomizeAuthenticationToken token) {
        super(token);
        this.refreshToken = token.getPrincipal().toString();
        Set<String> requestedScopes = null;
        if (StrUtil.isNotBlank((String) token.getCredentials())) {
            requestedScopes = new HashSet<>(StrUtil.split((String) token.getCredentials(), " "));
        }
        this.scopes = requestedScopes;
    }
}

