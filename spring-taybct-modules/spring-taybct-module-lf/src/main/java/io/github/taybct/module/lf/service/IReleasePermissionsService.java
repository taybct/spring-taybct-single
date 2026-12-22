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
import io.github.taybct.module.lf.domain.ReleasePermissions;
import io.github.taybct.tool.core.mybatis.support.SqlPageParams;

import java.util.List;

/**
 * @author admin
 * <br>description 针对表【lf_release_permissions(流程发布权限表，用于关联指定流程，可以被哪些角色或者用户看到)】的数据库操作Service
 * @since 2023-07-03 11:32:23
 */
public interface IReleasePermissionsService extends IService<ReleasePermissions> {

    /**
     * 分配发布查看权限
     *
     * @param list 权限列表
     * @return boolean
     */
    boolean permissions(List<ReleasePermissions> list);

    /**
     * 获取流程发布权限分配
     *
     * @param releaseId      流程发布 id
     * @param userId         用户 id
     * @param sqlPageParams 分布查询条件
     * @return list
     */
    List<ReleasePermissions> getPermissions(Long releaseId
            , Long userId
            , SqlPageParams sqlPageParams);
}
