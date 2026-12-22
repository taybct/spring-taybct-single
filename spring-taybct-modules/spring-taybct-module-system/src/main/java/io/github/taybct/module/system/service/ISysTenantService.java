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

package io.github.taybct.module.system.service;

import io.github.taybct.api.system.domain.SysTenant;
import io.github.taybct.tool.core.bean.service.IBaseService;

import java.util.List;

/**
 * 针对表【sys_tenant(租户表)】的数据库操作Service
 *
 * @author xijieyin <br> 2022/8/17 10:27
 * @see SysTenant
 * @since 1.0.1
 */
public interface ISysTenantService extends IBaseService<SysTenant> {

    /**
     * 获取用户拥有的关联的租户
     *
     * @return List&lt;SysTenant&gt;
     * @author xijieyin <br> 2022/8/17 10:44
     * @since 1.0.1
     */
    List<SysTenant> listUserTenant();

}
