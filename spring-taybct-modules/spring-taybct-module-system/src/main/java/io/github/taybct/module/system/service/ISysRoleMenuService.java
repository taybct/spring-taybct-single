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
import io.github.taybct.api.system.domain.SysRoleMenu;
import io.github.taybct.api.system.vo.SysRoleMenuVO;

import java.util.Collection;
import java.util.List;

/**
 * 角色菜单关联表操作的 service
 *
 * @author xijieyin <br> 2022/8/5 22:05
 * @see SysRoleMenu
 * @since 1.0.0
 */
public interface ISysRoleMenuService extends IService<SysRoleMenu> {

    /**
     * 获取角色菜单关联列表
     *
     * @param dto 请求参数
     * @return {@code List<SysRoleMenuVO>}
     * @author xijieyin <br> 2022/8/5 22:05
     * @since 1.0.0
     */
    List<SysRoleMenuVO> list(SysRoleMenu dto);

    /**
     * 批量保存
     *
     * @param entityList 角色菜单关联
     * @param primaryBy  根据角色或者菜单来关联
     * @return boolean
     */
    boolean saveBatch(Collection<SysRoleMenu> entityList, Integer primaryBy);

}
