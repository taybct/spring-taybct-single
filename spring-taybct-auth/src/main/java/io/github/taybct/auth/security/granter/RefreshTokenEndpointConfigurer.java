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

package io.github.taybct.auth.security.granter;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;

import java.util.function.Function;

/**
 * 自定义 token 鉴权，这里要实现的 {@code Function<OAuth2Authorization, UserDetails>} 是实现你自定义的鉴权模式将要如何刷新 token
 *
 * @author XiJieYin <br> 2023/4/11 14:00
 */
public abstract class RefreshTokenEndpointConfigurer implements IOtherTokenEndpointConfigurer, Function<OAuth2Authorization, UserDetails> {

    /**
     * 用于刷新模式下刷新 token,支持的鉴权类型
     *
     * @param authorizationGrantType 鉴权类型，这个可以从 token 管理里面的刷新 token 中获取到
     * @return 是否支持
     */
    public abstract boolean support(AuthorizationGrantType authorizationGrantType);

}
