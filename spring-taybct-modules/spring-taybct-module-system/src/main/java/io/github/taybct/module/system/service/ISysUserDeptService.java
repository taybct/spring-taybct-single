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
import io.github.taybct.api.system.domain.SysUserDept;

import java.util.Set;

/**
 * 针对表【sys_user_dept(用户部门关联表，可以知道用户有多少部门，也可以知道部门有多少用户)】的数据库操作Service
 *
 * @author admin
 * 2023-06-14 17:40:21
 */
public interface ISysUserDeptService extends IService<SysUserDept> {

    /**
     * 更新用户部门关联
     *
     * @param entityList 关联集合
     * @return 是否关联成功
     */
    boolean updateUserDept(Set<SysUserDept> entityList);

}
