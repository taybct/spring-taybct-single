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

package io.github.taybct.api.system.mapper;


import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.github.taybct.api.system.domain.SysPermission;
import io.github.taybct.api.system.vo.PermissionVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * @author xijieyin
 * @see SysPermission
 */
public interface SysPermissionMapper extends BaseMapper<SysPermission> {

    /**
     * 查询列表 VO
     *
     * @param params 请求参数
     * @param authorities 当前用户的角色编码
     * @param isRoot 是否为超级管理员
     * @return {@code List<PermissionVO>}
     * @author xijieyin <br> 2022/9/21 9:58
     * @since 1.0.4
     */
    List<PermissionVO> selectListVO(@Param("params") SysPermission params,
                                    @Param("authorities") Set<String> authorities, @Param("isRoot") int isRoot);

    /**
     * 分页查询权限
     *
     * @param page   分页信息
     * @param params 请求参数
     * @param authorities 当前用户的角色编码
     * @param isRoot 是否为超级管理员
     * @return {@code IPage<PermissionVO>}
     */
    IPage<PermissionVO> selectPageVo(IPage<?> page, @Param("params") SysPermission params,
                                    @Param("authorities") Set<String> authorities, @Param("isRoot") int isRoot);

    /**
     * 获取所有的权限及该权限下的所有的角色
     *
     * @return {@code List<PermissionVO>}
     */
    @InterceptorIgnore(tenantLine = "true")
    List<PermissionVO> loadPermissionRoles();

}
