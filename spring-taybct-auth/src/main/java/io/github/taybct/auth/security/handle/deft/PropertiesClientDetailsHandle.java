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

package io.github.taybct.auth.security.handle.deft;

import cn.hutool.core.bean.BeanUtil;
import io.github.taybct.api.system.domain.SysOauth2Client;
import io.github.taybct.auth.security.handle.IClientDetailsHandle;
import io.github.taybct.auth.security.prop.ClientConfig;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/**
 * 配置文件获取客户端
 *
 * @author xijieyin
 */
@NoArgsConstructor
@AllArgsConstructor
public class PropertiesClientDetailsHandle implements IClientDetailsHandle {

    private ClientConfig clientConfig;

    @Override
    public SysOauth2Client getClientById(String clientId) {
        if (clientConfig.getClientId() != null && clientConfig.getClientId().equalsIgnoreCase(clientId)) {
            return BeanUtil.copyProperties(clientConfig, SysOauth2Client.class);
        } else {
            for (SysOauth2Client client : clientConfig.getClients()) {
                if (client.getClientId().equalsIgnoreCase(clientId)) {
                    return BeanUtil.copyProperties(client, SysOauth2Client.class);
                }
            }
        }
        return null;
    }

}
