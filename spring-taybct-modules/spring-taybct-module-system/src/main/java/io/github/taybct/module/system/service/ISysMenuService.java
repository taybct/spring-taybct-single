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


import io.github.taybct.api.system.domain.SysMenu;
import io.github.taybct.api.system.dto.SysMenuQueryDTO;
import io.github.taybct.api.system.vo.RouterPerm;
import io.github.taybct.api.system.vo.RouterVO;
import io.github.taybct.api.system.vo.SysMenuVO;
import io.github.taybct.tool.core.bean.service.IBaseService;
import io.github.taybct.tool.core.mybatis.support.SqlPageParams;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 菜单表操作的 service
 *
 * @author xijieyin <br> 2022/8/5 22:02
 * @see SysMenu
 * @since 1.0.0
 */
public interface ISysMenuService extends IBaseService<SysMenu> {

    /**
     * 获取菜单列表
     *
     * @param sqlPageParams sql 查询参数
     * @return {@code List<SysMenuVO>}
     * @author xijieyin <br> 2022/8/5 22:03
     * @since 1.0.0
     */
    List<SysMenuVO> list(Map<String, Object> sqlPageParams);

    List<SysMenuVO> list(SysMenuQueryDTO dto, SqlPageParams pageParams);

    /**
     * 根据角色 code 获取权限列表
     *
     * @return {@code LinkedHashSet<RouterVO>}
     * @author xijieyin <br> 2022/12/6 11:23
     * @since 1.0.0
     */
    List<RouterVO> loadRouterByRoleCode();

    /**
     * 获取用户权限
     *
     * @return {@code Set<RouterPerm>}
     * @author xijieyin <br> 2022/12/6 11:24
     * @since 1.0.0
     */
    Set<RouterPerm> loadPermByRoleCode();

}
