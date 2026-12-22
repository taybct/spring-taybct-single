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
import io.github.taybct.api.system.dto.OAuth2UserDTO;
import io.github.taybct.auth.security.handle.IUserDetailsHandle;
import io.github.taybct.auth.security.prop.UserConfig;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/**
 * @author xijieyin
 */
@NoArgsConstructor
@AllArgsConstructor
public class PropertiesUserDetailsHandle implements IUserDetailsHandle {

    private UserConfig userConfig;

    @Override
    public OAuth2UserDTO getUserByUsername(String username) {
        if (userConfig.getUsername() != null && userConfig.getUsername().equalsIgnoreCase(username)) {
            return BeanUtil.copyProperties(userConfig, OAuth2UserDTO.class);
        } else {
            for (OAuth2UserDTO user : userConfig.getUsers()) {
                if (user.getUsername().equalsIgnoreCase(username)) {
                    return BeanUtil.copyProperties(user, OAuth2UserDTO.class);
                }
            }
        }
        return null;
    }
}
