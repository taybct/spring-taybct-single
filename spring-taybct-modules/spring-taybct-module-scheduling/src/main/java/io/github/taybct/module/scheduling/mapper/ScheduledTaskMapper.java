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
import io.github.taybct.module.scheduling.domain.ScheduledTask;

import java.util.List;

/**
 * 针对表【scheduled_task(调度任务)】的数据库操作Mapper
 *
 * @author 24154
 * @see ScheduledTask
 */
public interface ScheduledTaskMapper extends BaseMapper<ScheduledTask> {

    /**
     * 获取程序初始化需要自启的任务信息
     *
     * @return {@code List<ScheduledTask>}
     */
    @InterceptorIgnore(tenantLine = "true")
    List<ScheduledTask> getAllNeedStartTask();

}




