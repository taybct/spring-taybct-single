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
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.github.taybct.module.lf.domain.Release;
import io.github.taybct.module.lf.dto.ReleasePublishDTO;
import io.github.taybct.module.lf.dto.ReleaseQueryDTO;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;

/**
 * @author admin
 * <br>description 针对表【lf_release(流程发布表)】的数据库操作Mapper
 * @see Release
 * @since 2023-07-03 11:31:36
 */
public interface ReleaseMapper extends BaseMapper<Release> {

    /**
     * 发布流程图
     *
     * @param dto 数据
     * @return 影响行数
     */
    int publish(@Param("dto") Collection<ReleasePublishDTO> dto);

    //    @DataScope(alias = "lf_release"
//            , field = "id"
//            , type = DataScopeType.MULTI
//            , multiTable = "lf_release_permissions"
//            , multiFiled = "release_id"
//            , multiDeptId = "dept_id"
//            , notExistDealType = DataScopeGetNotDealType.ALLOW
//    )
    <P extends IPage<Release>> P page(P page, @Param("dto") ReleaseQueryDTO dto);

    //    @DataScope(alias = "lf_release"
//            , field = "id"
//            , type = DataScopeType.MULTI
//            , multiTable = "lf_release_permissions"
//            , multiFiled = "release_id"
//            , multiDeptId = "dept_id"
//            , notExistDealType = DataScopeGetNotDealType.ALLOW
//    )
    Release selectByPrimaryKey(Long id);

}




