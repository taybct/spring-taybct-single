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
 * 授权客户端类型
 *
 * @author xijieyin <br> 2022/8/5 18:30
 * @since 1.0.0
 */
public interface OAuthClientType {
    /**
     * 管理 pc 端
     */
    String ADMIN_PC = "taybct_pc";
    /**
     * App h5 端
     */
    String H5_APP = "taybct_h5";
    /**
     * 微信小程序端
     */
    String WECHAT_APP = "taybct_wechat";

}
