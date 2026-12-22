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
import io.github.taybct.api.system.domain.SysRoleDept;

import java.util.Set;

/**
 * 针对表【sys_role_dept(角色部门关联表，可以知道角色有多少部门，也可以知道部门有多少角色)】的数据库操作Service
 *
 * @author admin
 * 2023-06-14 17:40:21
 */
public interface ISysRoleDeptService extends IService<SysRoleDept> {

    /**
     * 更新角色部门关联
     *
     * @param entityList 关联集合
     * @return 是否关联成功
     */
    boolean updateRoleDept(Set<SysRoleDept> entityList);

}
