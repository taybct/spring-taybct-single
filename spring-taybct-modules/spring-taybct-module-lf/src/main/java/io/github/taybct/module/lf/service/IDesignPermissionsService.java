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

package io.github.taybct.module.lf.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.github.taybct.module.lf.domain.DesignPermissions;
import io.github.taybct.module.lf.enums.DesignPermissionsType;
import io.github.taybct.tool.core.mybatis.support.SqlPageParams;

import java.util.Collection;
import java.util.List;

/**
 * @author admin
 * <br>description 针对表【lf_design_permissions(流程图权限表)】的数据库操作Service
 * @since 2023-07-06 10:21:37
 */
public interface IDesignPermissionsService extends IService<DesignPermissions> {
    /**
     * 检查是否有操作设计图的权限
     *
     * @param designIdList     流程图 id 列表
     * @param permissionsTypes 要检查的权限类型
     * @return boolean
     */
    boolean checkPermission(Collection<Long> designIdList, DesignPermissionsType[] permissionsTypes);

    /**
     * 分享设计
     *
     * @param list 设计列表
     * @return boolean
     */
    boolean shareDesign(List<DesignPermissions> list);

    /**
     * 获取流程设计权限分配
     *
     * @param designId       流程 id
     * @param userId         用户 id
     * @param sqlPageParams 分布查询条件
     * @return list
     */
    List<DesignPermissions> getPermissions(Long designId
            , Long userId
            , SqlPageParams sqlPageParams);

}
