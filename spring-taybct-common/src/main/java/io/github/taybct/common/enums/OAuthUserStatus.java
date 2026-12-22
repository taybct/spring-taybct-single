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
 * 用户状态
 *
 * @author xijieyin <br> 2022/8/5 18:30
 * @since 1.0.0
 */
public record OAuthUserStatus(Byte status, String description) implements Serializable {

    /**
     * 可用
     */
    public static final OAuthUserStatus ENABLE = new OAuthUserStatus((byte) 1, "可用");
    /**
     * 不可用
     */
    public static final OAuthUserStatus DISABLE = new OAuthUserStatus((byte) 0, "不可用");
    /**
     * 冻结
     */
    public static final OAuthUserStatus FREEZE = new OAuthUserStatus((byte) -1, "冻结");

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || this.getClass() != obj.getClass()) {
            return false;
        }
        OAuthUserStatus that = (OAuthUserStatus) obj;
        return this.status().equals(that.status());
    }

    @Override
    public int hashCode() {
        return this.status().hashCode();
    }

}
