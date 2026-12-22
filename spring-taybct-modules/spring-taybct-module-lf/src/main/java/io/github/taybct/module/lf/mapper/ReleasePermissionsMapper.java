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

package io.github.taybct.module.lf.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.taybct.module.lf.domain.ReleasePermissions;
import org.apache.ibatis.annotations.Param;

/**
 * @author admin
 * <br>description 针对表【lf_release_permissions(流程发布权限表，用于关联指定流程，可以被哪些角色或者用户看到)】的数据库操作Mapper
 * @see ReleasePermissions
 * @since 2023-07-03 11:32:23
 */
public interface ReleasePermissionsMapper extends BaseMapper<ReleasePermissions> {

    /**
     * 发布流程设计权限复制
     *
     * @param id        主键
     * @param releaseId 发布 id
     * @param designId  设计图 id
     * @return 影响行数
     */
    int publishPermission(@Param("id") Long id
            , @Param("releaseId") Long releaseId
            , @Param("designId") Long designId);

}




