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

package io.github.taybct.module.system.dubbo;

import io.github.taybct.api.system.feign.IPermClient;
import io.github.taybct.module.system.service.ISysRolePermissionService;
import io.github.taybct.tool.core.result.R;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.ConfigCenterConfig;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;

/**
 * @author xijieyin <br> 2023/1/6 11:27
 */
@DubboService(protocol = "dubbo")
@RequiredArgsConstructor
@AutoConfiguration
@ConditionalOnClass(ConfigCenterConfig.class)
public class PermClientImpl implements IPermClient {

    final ISysRolePermissionService sysRolePermissionService;

    @Override
    public R<?> iniConfig() {
        // TODO 初始化角色权限配置后，可以配置角色有的权限，如果不配置权限有哪些角色，默认这个权限是开放的
        sysRolePermissionService.iniConfig();
        return R.ok();
    }
}
