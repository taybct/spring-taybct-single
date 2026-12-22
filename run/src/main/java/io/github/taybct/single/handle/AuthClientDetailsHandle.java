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

package io.github.taybct.single.handle;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.github.taybct.api.system.domain.SysOauth2Client;
import io.github.taybct.auth.security.handle.IClientDetailsHandle;
import io.github.taybct.module.system.service.ISysOauth2ClientService;
import lombok.RequiredArgsConstructor;

/**
 * @author xijieyin
 * @createTime 2022/4/21 23:06
 * @description
 */
@RequiredArgsConstructor
public class AuthClientDetailsHandle implements IClientDetailsHandle {

    final ISysOauth2ClientService sysOauth2ClientService;

    @Override
    public SysOauth2Client getClientById(String clientId) {
        return sysOauth2ClientService.getOne(Wrappers.<SysOauth2Client>lambdaQuery().eq(SysOauth2Client::getClientId, clientId));
    }
}
