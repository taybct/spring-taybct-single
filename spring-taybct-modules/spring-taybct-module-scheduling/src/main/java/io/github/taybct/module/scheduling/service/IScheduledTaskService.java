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

package io.github.taybct.module.scheduling.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.github.taybct.module.scheduling.domain.ScheduledTask;
import io.github.taybct.module.scheduling.vo.ScheduledTaskVO;
import io.github.taybct.tool.core.bean.service.IBaseService;

import java.util.List;
import java.util.Map;

/**
 * 针对表【scheduled_task(调度任务)】的数据库操作Service
 *
 * @author 24154
 */
public interface IScheduledTaskService extends IBaseService<ScheduledTask> {
    /**
     * 任务分页（状态扩展）
     *
     * @param sqlPageParams {@literal sql 查询参数}
     * @return {@code IPage<ScheduledTaskVO>} 任务分页
     */
    IPage<ScheduledTaskVO> taskPage(Map<String, Object> sqlPageParams);

    /**
     * 获取需要自动启动的任务列表
     *
     * @return {@code List<ScheduledTask>} 需要启动的任务列表
     * @author xijieyin <br> 2022/12/6 11:19
     * @since 1.0.0
     */
    List<ScheduledTask> getAllNeedStartTask();

}
