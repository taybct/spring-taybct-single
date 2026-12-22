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

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.github.taybct.module.lf.domain.Release;
import io.github.taybct.module.lf.dto.ReleasePublishDTO;
import io.github.taybct.module.lf.dto.ReleaseQueryDTO;
import io.github.taybct.tool.core.bean.service.IBaseService;
import io.github.taybct.tool.core.mybatis.support.SqlPageParams;

/**
 * @author admin
 * <br>description 针对表【lf_release(流程发布表)】的数据库操作Service
 * @since 2023-07-03 11:31:36
 */
public interface IReleaseService extends IBaseService<Release> {

    /**
     * 发布流程图
     *
     * @param dto 数据
     * @return 是否发布成功
     */
    boolean publish(ReleasePublishDTO dto);

    /**
     * 发布列表
     *
     * @param dto            查询参数
     * @param sqlPageParams 分页参数
     * @return page
     */
    IPage<? extends Release> publishList(ReleaseQueryDTO dto, SqlPageParams sqlPageParams);

    /**
     * 发布详情
     *
     * @param id 发布 id
     * @return Release
     */
    Release detail(Long id);

}
