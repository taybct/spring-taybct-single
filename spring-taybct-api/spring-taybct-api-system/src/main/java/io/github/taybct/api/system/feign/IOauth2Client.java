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

import io.github.taybct.api.system.dto.OAuth2ClientDTO;
import io.github.taybct.api.system.feign.factory.Oauth2ClientFallbackFactory;
import io.github.taybct.common.constants.ServeConstants;
import io.github.taybct.tool.core.constant.AppConstants;
import io.github.taybct.tool.core.result.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * 客户端 Feign 调用
 *
 * @author xijieyin <br> 2022/8/5 10:08
 * @since 1.0.0
 */
@FeignClient(primary = false, contextId = "oauth2Client", value = ServeConstants.SERVE_ID_SYSTEM, fallbackFactory = Oauth2ClientFallbackFactory.class)
public interface IOauth2Client {

    /**
     * 根据客户端 id 获取到客户端的信息
     *
     * @param clientId 客户商 id
     * @return {@code R<OAuth2ClientDTO>}
     * @author xijieyin <br> 2022/8/5 10:09
     * @since 1.0.0
     */
    @RequestMapping(value = "v" + AppConstants.DEFAULT_API_VERSION + "/oauth2Client/clientId/{clientId}", method = {RequestMethod.POST})
    R<OAuth2ClientDTO> getOauth2ClientById(@PathVariable(value = "clientId") String clientId);
}
