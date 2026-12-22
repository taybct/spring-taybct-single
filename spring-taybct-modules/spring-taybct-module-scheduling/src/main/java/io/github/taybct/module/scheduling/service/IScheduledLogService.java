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

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import io.github.taybct.module.scheduling.domain.ScheduledLog;

import java.util.Map;

/**
 * 针对表【scheduled_log(调度日志)】的数据库操作Service
 *
 * @author 24154
 */
public interface IScheduledLogService extends IService<ScheduledLog> {

    /**
     * 日志记录者
     *
     * @param record 记录
     */
    void logRecorder(JSONObject record);

    /**
     * 分页
     *
     * @param sqlPageParams {@literal sql 查询参数}
     * @return 分页
     */
    IPage<ScheduledLog> page(Map<String, Object> sqlPageParams);


}
