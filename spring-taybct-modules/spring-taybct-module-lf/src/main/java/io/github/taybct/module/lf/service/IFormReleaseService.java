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
import io.github.taybct.module.lf.domain.FormRelease;
import io.github.taybct.module.lf.dto.FormReleasePublishDTO;
import io.github.taybct.module.lf.dto.FormReleaseQueryDTO;
import io.github.taybct.tool.core.bean.service.IBaseService;
import io.github.taybct.tool.core.mybatis.support.SqlPageParams;

/**
 * @author admin
 * <br>description 针对表【lf_form_release(流程表单发布表)】的数据库操作Service
 * @since 2023-07-21 15:18:29
 */
public interface IFormReleaseService extends IBaseService<FormRelease> {

    /**
     * 发布表单
     *
     * @param dto 数据
     * @return 是否发布成功
     */
    boolean publish(FormReleasePublishDTO dto);

    /**
     * 发布表单列表
     *
     * @param dto            查询参数
     * @param sqlPageParams 分页参数
     * @return page
     */
    IPage<? extends FormRelease> publishList(FormReleaseQueryDTO dto, SqlPageParams sqlPageParams);

}
