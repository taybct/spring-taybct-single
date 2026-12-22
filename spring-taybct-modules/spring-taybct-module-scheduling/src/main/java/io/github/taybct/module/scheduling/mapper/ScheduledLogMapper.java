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

package io.github.taybct.module.scheduling.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.taybct.module.scheduling.domain.ScheduledLog;

/**
 * 针对表【scheduled_log(调度日志)】的数据库操作Mapper
 *
 * @author 24154
 * @see ScheduledLog
 */
public interface ScheduledLogMapper extends BaseMapper<ScheduledLog> {

    /**
     * 因为记录日志是不会知道是哪个租户的，所以这里插入操作是可以直接指定插入到哪个租户里面的
     *
     * @param entity 日志实体
     * @return int
     */
    @Override
    @InterceptorIgnore(tenantLine = "true")
    int insert(ScheduledLog entity);

}




