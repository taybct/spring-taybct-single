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

package io.github.taybct.module.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.taybct.module.system.domain.VueTemplate;
import io.github.taybct.tool.core.mybatis.constant.Constants;
import io.github.taybct.tool.core.mybatis.util.MybatisOptional;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 针对表【t_vue_template(前端通用模板)】的数据库操作Mapper
 * </pre>
 *
 * @author SuMuYue
 * @see VueTemplate
 * @since 2025-08-15 11:12:11
 */
public interface VueTemplateMapper extends BaseMapper<VueTemplate> {

    /**
     * 查询 Map 列表
     *
     * @param mybatisOptional MyBatis 可选项
     * @return 返回列表数据
     */
    @MapKey("t_vue_template_id")
    List<Map<String, Object>> listMap(@Param(Constants.MYBATIS_OPTIONAL) MybatisOptional<? extends VueTemplate> mybatisOptional);

    /**
     * 根据条件批量更新
     *
     * @param mybatisOptional MyBatis 可选项
     * @return 影响的行数
     */
    int updateBatchByCondition(@Param(Constants.MYBATIS_OPTIONAL) MybatisOptional<? extends VueTemplate> mybatisOptional);

    /**
     * 查询记录条数
     *
     * @param mybatisOptional MyBatis 可选项
     * @return 数量
     */
    long total(@Param(Constants.MYBATIS_OPTIONAL) MybatisOptional<? extends VueTemplate> mybatisOptional);

    /**
     * 分页查询
     *
     * @param mybatisOptional MyBatis 可选项
     * @return 分页数据
     */
    List<? extends VueTemplate> page(@Param(Constants.MYBATIS_OPTIONAL) MybatisOptional<? extends VueTemplate> mybatisOptional);

    /**
     * 查询单个
     *
     * @param mybatisOptional MyBatis 可选项
     * @return 元素标签详情
     */
    <E extends VueTemplate> E detail(@Param(Constants.MYBATIS_OPTIONAL) MybatisOptional<? extends VueTemplate> mybatisOptional);

}
