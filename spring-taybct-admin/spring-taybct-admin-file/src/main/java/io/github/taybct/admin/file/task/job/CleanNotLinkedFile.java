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

package io.github.taybct.admin.file.task.job;

import com.alibaba.fastjson2.JSONObject;
import io.github.taybct.admin.file.service.ISysFileService;
import io.github.taybct.common.message.scheduledlog.ScheduledLogDTO;
import io.github.taybct.tool.core.annotation.Scheduler;
import io.github.taybct.tool.core.message.IMessageSendService;
import io.github.taybct.tool.scheduling.job.RedisScheduledTaskJob;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.Map;
import java.util.function.Consumer;

/**
 * 清理无效的文件
 */
@Slf4j
@Scheduler("cleanNotLinkedFile")
public class CleanNotLinkedFile extends RedisScheduledTaskJob {

    ISysFileService sysFileService;

    public CleanNotLinkedFile(RedisTemplate<String, String> redisTemplate, Environment env) {
        super(redisTemplate, env);
    }

    @Resource
    private IMessageSendService messageSendService;

    @Override
    protected Consumer<JSONObject> getLogRecorder() {
        return json -> messageSendService.send(new ScheduledLogDTO(json));
    }

    @Override
    public void run(Map<String, Object> params) throws Exception {
        log.debug("cleanNotLinkedFile => 当前线程名称 {} ", Thread.currentThread().getName());
        log.debug(">>>>>> 清理无效的文件 开始 >>>>>> ");
        sysFileService.cleanNotLinkedFile(params);
        log.debug(">>>>>> 清理无效的文件 结束 >>>>>> ");
    }

}
