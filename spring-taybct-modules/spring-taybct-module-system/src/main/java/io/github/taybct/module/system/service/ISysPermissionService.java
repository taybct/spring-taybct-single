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
import io.github.taybct.api.system.domain.SysPermission;
import io.github.taybct.api.system.dto.SysPermissionFilterDTO;
import io.github.taybct.api.system.vo.PermissionGroupVO;
import io.github.taybct.api.system.vo.PermissionVO;
import io.github.taybct.tool.core.bean.service.IBaseService;
import io.github.taybct.tool.core.mybatis.support.SqlPageParams;

import java.util.List;

/**
 * 权限关联表操作的 service
 *
 * @author xijieyin <br> 2022/8/5 22:04
 * @see SysPermission
 * @since 1.0.0
 */
public interface ISysPermissionService extends IBaseService<SysPermission> {

    /**
     * 带菜单信息的权限列表
     *
     * @param dto {@literal 请求参数}
     * @return {@code List<PermissionVO>}
     * @author xijieyin <br> 2022/9/21 10:01
     * @since 1.0.4
     */
    List<PermissionVO> listWithMenu(SysPermission dto);

    /**
     * 带菜单信息的权限分组（按菜单分组）
     *
     * @param dto {@literal 请求参数}
     * @return {@code List<PermissionGroupVO>}
     * @author xijieyin <br> 2022/9/21 10:13
     * @since 1.0.4
     */
    List<PermissionGroupVO> listGroupWithMenu(SysPermission dto);

    /**
     * 带菜单信息的权限分页
     *
     * @param dto 查询条件
     * @param pageParams {@literal sql 查询参数}
     * @return {@code IPage<PermissionVO>}
     */
    IPage<PermissionVO> pageWithMenu(SysPermissionFilterDTO dto, SqlPageParams pageParams);

}
