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
import io.github.taybct.api.system.domain.SysRolePermission;

import java.util.Collection;

/**
 * 角色权限关联
 *
 * @author xijieyin <br> 2022/8/5 22:08
 * @see SysRolePermission
 * @since 1.0.0
 */
public interface ISysRolePermissionService extends IService<SysRolePermission> {


    /**
     * 批量保存
     *
     * @param entityList 批量保存的值
     * @param primaryBy  以什么为主 1 角色，2 权限
     * @return boolean
     */
    boolean saveBatch(Collection<SysRolePermission> entityList, Integer primaryBy);


    /**
     * 清理脏数据
     */
    void clearDirtyData();

    /**
     * 初始化角色权限
     */
    void iniConfig();
}
