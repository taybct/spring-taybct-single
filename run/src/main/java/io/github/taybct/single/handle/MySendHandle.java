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

package io.github.taybct.single.handle;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import io.github.taybct.admin.file.domain.SysFile;
import io.github.taybct.admin.file.service.ISysFileService;
import io.github.taybct.admin.log.domain.ApiLog;
import io.github.taybct.admin.log.service.IApiLogService;
import io.github.taybct.admin.log.service.IScheduledLogCentralizedService;
import io.github.taybct.common.message.scheduledlog.ScheduledLogDTO;
import io.github.taybct.common.message.sysfile.FileSendDTO;
import io.github.taybct.module.scheduling.service.IScheduledLogService;
import io.github.taybct.tool.scheduledlogcentralized.service.IScheduledLogCentralizedFinishedActionService;
import io.github.taybct.tool.scheduledlogcentralized.entity.ScheduledLogCentralized;
import io.github.taybct.tool.core.message.IMessageSendService;
import io.github.taybct.tool.core.message.Message;
import io.github.taybct.tool.core.message.apilog.ApiLogDTO;
import io.github.taybct.tool.core.message.scheduledLogCentralized.ScheduledLogCentralizedDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingClass;

import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @author xijieyin
 * @createTime 2022/7/27 11:06
 * @description
 */
@Slf4j
@AutoConfiguration
@RequiredArgsConstructor
@ConditionalOnMissingClass({"org.springframework.amqp.rabbit.core.RabbitTemplate"})
public class MySendHandle implements IMessageSendService {

    ExecutorService cachedThreadPool = Executors.newCachedThreadPool();
    final IApiLogService apiLogService;
    final IScheduledLogService scheduledLogService;
    final ISysFileService sysFileService;
    final IScheduledLogCentralizedService scheduledLogCentralizedService;
    final IScheduledLogCentralizedFinishedActionService scheduledLogCentralizedFinishedActionService;

    @Override
    public void send(Message message) {
        cachedThreadPool.execute(() -> {
            // TODO，这里根据消息的类型来做对应的处理
            // 日志管理模块，自己就是管理模块，所以这里直接就写库了
            if (message instanceof ApiLogDTO) {
                ApiLog apiLog = JSONObject.parseObject(message.getPayload(), ApiLog.class);
                apiLogService.save(apiLog);
            }
            if (message instanceof ScheduledLogDTO) {
                scheduledLogService.logRecorder(JSONObject.parseObject(message.getPayload()));
            }
            if (message instanceof FileSendDTO) {
                sysFileService.link(JSONArray.parseArray(message.getPayload()).toJavaList(SysFile.class));
            }
            if (message instanceof ScheduledLogCentralizedDTO){

                ScheduledLogCentralized scheduledLogCentralized = JSONObject.parseObject(message.getPayload(), ScheduledLogCentralized.class);
                scheduledLogCentralized.setId(IdWorker.getId());
                scheduledLogCentralized.setInsertTime(LocalDateTime.now());
                try {
                    scheduledLogCentralizedService.save(scheduledLogCentralized);
                } finally {
                    //插入的数据是调用成功/失败，之后需要做什么
                    scheduledLogCentralizedFinishedActionService.afterFailed(scheduledLogCentralized);
                }
            }
        });
    }

}
