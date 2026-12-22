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

/**
 * 请求头常量
 *
 * @author XiJieYin <br> 2023/5/22 14:17
 */
public interface HeaderConstants {

    /**
     * 自定义认证前缀
     */
    String CUSTOMIZE_PREFIX = "taybct ";

    /**
     * 微信 openid
     */
    String WX_OPENID_KEY = "wx_openid";

    /**
     * 微信登录唯一标识
     */
    String WX_STATE_KEY = "wx_state";

    /**
     * 手机号码
     */
    String PHONE_KEY = "phone";

    /**
     * 验证码
     */
    String VERIFY_KEY = "verify";

}
