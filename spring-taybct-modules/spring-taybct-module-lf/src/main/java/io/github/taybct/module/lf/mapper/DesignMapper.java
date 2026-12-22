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

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import io.github.taybct.module.lf.domain.Design;
import io.github.taybct.tool.core.annotation.DataScope;
import io.github.taybct.tool.core.enums.DataScopeGetNotDealType;
import io.github.taybct.tool.core.enums.DataScopeType;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author admin
 * <br>description 针对表【lf_design(流程图设计)】的数据库操作Mapper
 * @see Design
 * @since 2023-04-18 17:11:59
 */
public interface DesignMapper extends BaseMapper<Design> {

    @Override
    @DataScope(alias = "lf_design"
            , field = "id"
            , type = DataScopeType.MULTI
            , multiTable = "lf_design_permissions"
            , multiFiled = "design_id"
            , multiDeptId = "dept_id"
            , notExistDealType = DataScopeGetNotDealType.ALLOW
    )
    default <P extends IPage<Design>> P selectPage(P page, @Param(Constants.WRAPPER) Wrapper<Design> queryWrapper) {
        page.setRecords(selectList(page, queryWrapper));
        return page;
    }

    @DataScope(alias = "lf_design"
            , field = "id"
            , type = DataScopeType.MULTI
            , multiTable = "lf_design_permissions"
            , multiFiled = "design_id"
            , multiDeptId = "dept_id"
            , notExistDealType = DataScopeGetNotDealType.ALLOW
    )
    @Override
    List<Design> selectList(@Param(Constants.WRAPPER) Wrapper<Design> queryWrapper);
}
