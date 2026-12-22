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

package io.github.taybct.auth.handle;

import io.github.taybct.api.system.domain.SysOauth2Client;
import io.github.taybct.api.system.dto.OAuth2ClientDTO;
import io.github.taybct.api.system.feign.IOauth2Client;
import io.github.taybct.auth.security.handle.IClientDetailsHandle;
import io.github.taybct.tool.core.result.R;

public class AuthClientDetailsHandle implements IClientDetailsHandle {

    private final IOauth2Client oauth2Client;

    public AuthClientDetailsHandle(IOauth2Client oauth2Client) {
        this.oauth2Client = oauth2Client;
    }

    @Override
    public SysOauth2Client getClientById(String clientId) {
        R<OAuth2ClientDTO> dto = oauth2Client.getOauth2ClientById(clientId);
        if (dto.isOk() && dto.hasData()) {
            return dto.getData();
        }
        return null;
    }
}
