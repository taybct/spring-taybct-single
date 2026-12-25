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


import com.baomidou.mybatisplus.core.metadata.IPage;
import io.github.taybct.api.system.domain.SysRole;
import io.github.taybct.api.system.dto.SysRoleQueryDTO;
import io.github.taybct.tool.core.bean.service.IBaseService;
import io.github.taybct.tool.core.mybatis.support.SqlPageParams;

import java.util.List;

/**
 * 角色表操作的 service
 *
 * @author xijieyin <br> 2022/8/5 22:09
 * @see SysRole
 * @since 1.0.0
 */
public interface ISysRoleService extends IBaseService<SysRole> {

    IPage<SysRole> queryPage(SysRoleQueryDTO dto, SqlPageParams pageParams);

    List<SysRole> queryList(SysRoleQueryDTO dto, SqlPageParams pageParams);
    /**
     * 取角色列表（过滤出只有当前登录角色拥有的）
     *
     * @param dto {@literal 请求参数}
     * @return 过滤后的角色列表
     */
    List<SysRole> listFilterRole(SysRole dto);
}
