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

package io.github.taybct.common.enums;

import java.io.Serializable;

/**
 * 认证方式枚举
 *
 * @param value 值
 * @param label 标题
 * @author xijieyin <br> 2022/8/5 18:30
 * @since 1.0.0
 */
public record OAuthenticationMethodType(String value, String label) implements Serializable {
    /**
     * 用户名
     */
    public static final OAuthenticationMethodType USERNAME = new OAuthenticationMethodType("username", "用户名");
    /**
     * 手机号
     */
    public static final OAuthenticationMethodType PHONE = new OAuthenticationMethodType("phone", "手机号");
    /**
     * 微信 open id
     */
    public static final OAuthenticationMethodType OPENID = new OAuthenticationMethodType("openid", "微信 open id");
    /**
     * 用户 id
     */
    public static final OAuthenticationMethodType USERID = new OAuthenticationMethodType("userid", "用户 id");

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || this.getClass() != obj.getClass()) {
            return false;
        }
        OAuthenticationMethodType that = (OAuthenticationMethodType) obj;
        return this.value().equals(that.value());
    }

    @Override
    public int hashCode() {
        return this.value().hashCode();
    }

}
