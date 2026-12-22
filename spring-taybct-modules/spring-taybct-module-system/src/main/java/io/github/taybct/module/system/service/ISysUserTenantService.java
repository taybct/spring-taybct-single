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

import com.baomidou.mybatisplus.extension.service.IService;
import io.github.taybct.api.system.domain.SysUserTenant;

import java.util.Collection;

/**
 * 针对表【sys_user_tenant(用户_租户关联)】的数据库操作Service
 *
 * @author xijieyin <br> 2022/8/17 10:29
 * @see SysUserTenant
 * @since 1.0.1
 */
public interface ISysUserTenantService extends IService<SysUserTenant> {

    /**
     * 批量保存关联关系
     *
     * @param entityList 用户租户关联列表
     * @param primaryBy  以什么为主去保存 1 用户，其他 租户
     * @return boolean
     * @author xijieyin <br> 2022/8/17 14:05
     * @since 1.0.1
     */
    boolean saveBatch(Collection<SysUserTenant> entityList, Integer primaryBy);

}
