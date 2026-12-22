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

package io.github.taybct.common.constants;

import io.github.taybct.tool.core.constant.AuthHeaderConstants;
import io.github.taybct.tool.core.constant.TokenConstants;

/**
 * jwt token 的一些 key 的常量
 *
 * @author xijieyin <br> 2023/3/31 下午5:39
 */
public interface JwtTokenKeyConstants {
    /**
     * 域
     */
    String SCOPE = TokenConstants.SCOPE_KEY;
    /**
     * 客户端 id
     */
    String CLIENT_ID = TokenConstants.CLIENT_ID_KEY;
    /**
     * 授权认证类型
     */
    String GRANT_TYPE = AuthHeaderConstants.GRANT_TYPE_KEY;
    /**
     * 用户 id
     */
    String USER_ID = TokenConstants.USER_ID_KEY;

    /**
     * 认证方式,比如 username,phone... 这种可以知道是使用什么方式登录的
     */
    String AUTH_M = TokenConstants.AUTHENTICATION_METHOD;

    /**
     * 用户名
     */
    String USERNAME = TokenConstants.USER_NAME_KEY;

    /**
     * 权限(角色)列表
     */
    String AUTHORITIES = TokenConstants.JWT_AUTHORITIES_KEY;

}
