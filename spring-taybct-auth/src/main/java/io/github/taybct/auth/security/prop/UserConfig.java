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

package io.github.taybct.auth.security.prop;

import io.github.taybct.api.system.dto.OAuth2UserDTO;
import io.github.taybct.tool.core.constant.PropertiesPrefixConstants;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.io.Serial;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户信息配置，用于直接把用户信息存储在配置文件里面的情况
 *
 * @author xijieyin <br> 2022/8/5 12:27
 * @since 1.0.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AutoConfiguration
@ConfigurationProperties(prefix = PropertiesPrefixConstants.AUTH + ".user")
public class UserConfig extends OAuth2UserDTO {

    @Serial
    private static final long serialVersionUID = 7412558805216143878L;
    List<OAuth2UserDTO> users = new ArrayList<>();

}
