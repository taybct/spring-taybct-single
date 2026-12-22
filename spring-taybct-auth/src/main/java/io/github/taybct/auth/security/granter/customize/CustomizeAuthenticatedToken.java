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

import io.github.taybct.auth.security.config.AuthorizationServerConfig;
import lombok.Getter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.util.Collection;

/**
 * 已鉴权通过的 token？？？载体
 * <br>
 * 这个主要是为了来生成 token 用的
 *
 * @author xijieyin <br> 2022/12/29 16:21
 * @see AuthorizationServerConfig#jwtCustomizer
 */
public class CustomizeAuthenticatedToken extends AbstractAuthenticationToken {
    @Serial
    private static final long serialVersionUID = -622944963136741931L;
    /**
     * 用户名
     */
    @Getter
    private final String username;
    /**
     * 客户端 id
     */
    @Getter
    private final String clientId;
    /**
     * 用户详细
     */
    @Getter
    private final UserDetails userDetails;

    public CustomizeAuthenticatedToken(Collection<? extends GrantedAuthority> authorities
            , String clientId
            , UserDetails userDetails) {
        super(authorities);
        this.clientId = clientId;
        this.userDetails = userDetails;
        this.username = userDetails.getUsername();
    }

    @Override
    public Object getCredentials() {
        return null;
    }

    @Override
    public Object getPrincipal() {
        return this.username;
    }

}
