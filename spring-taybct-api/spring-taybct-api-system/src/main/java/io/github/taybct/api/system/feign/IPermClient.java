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

package io.github.taybct.api.system.feign;

import io.github.taybct.api.system.feign.factory.PermClientFallbackFactory;
import io.github.taybct.common.constants.ServeConstants;
import io.github.taybct.tool.core.constant.AppConstants;
import io.github.taybct.tool.core.result.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * 权限接口 Feign 调用
 *
 * @author xijieyin <br> 2022/8/5 10:10
 * @since 1.0.0
 */
@FeignClient(primary = false, contextId = "permClient", value = ServeConstants.SERVE_ID_SYSTEM, fallbackFactory = PermClientFallbackFactory.class)
public interface IPermClient {

    /**
     * 初始化角色权限配置
     *
     * @return {@code R<OAuth2ClientDTO>}
     * @author xijieyin <br> 2022/8/5 10:10
     * @since 1.0.0
     */
    @RequestMapping(value = "v" + AppConstants.DEFAULT_API_VERSION + "/rolePerm/iniConfig", method = {RequestMethod.POST})
    R<?> iniConfig();

}
