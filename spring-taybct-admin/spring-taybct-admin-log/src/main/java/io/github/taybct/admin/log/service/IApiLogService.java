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

package io.github.taybct.admin.log.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.github.taybct.admin.log.domain.ApiLog;
import io.github.taybct.admin.log.dto.ApiLogQueryDTO;
import io.github.taybct.tool.core.bean.service.IBaseService;
import io.github.taybct.tool.core.mybatis.support.SqlPageParams;

/**
 * 日志管理 Service
 *
 * @author xijieyin <br> 2022/8/4 19:21
 * @since 1.0.0
 */
public interface IApiLogService extends IBaseService<ApiLog> {

    IPage<? extends ApiLog> page(ApiLogQueryDTO dto, SqlPageParams sqlPageParams);

}
