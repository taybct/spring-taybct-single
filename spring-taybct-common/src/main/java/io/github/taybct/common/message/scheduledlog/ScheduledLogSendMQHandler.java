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

package io.github.taybct.common.message.scheduledlog;

import io.github.taybct.common.constants.TypeConstant;
import io.github.taybct.tool.core.message.IMessageSendHandler;
import io.github.taybct.tool.core.message.MessageProperties;
import io.github.taybct.tool.core.message.MessageType;
import io.github.taybct.tool.core.mq.BindingEQ;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.lang.NonNull;

/**
 * <pre>
 * 任务调度日志用 mq 发送配置
 * </pre>
 *
 * @author xijieyin
 * @since 2024/9/1 01:34
 */
@Slf4j
@RequiredArgsConstructor
public class ScheduledLogSendMQHandler implements IMessageSendHandler {

    final MessageProperties messageProperties;

    final RabbitTemplate rabbitTemplate;

    @Override
    @NonNull
    public MessageType getMessageType() {
        return TypeConstant.SCHEDULED_LOG;
    }

    @Override
    public boolean send(String message) {
        log.debug("\r\n==== 任务调度日志发送延迟队列 \r\n==== {}", message);
        rabbitTemplate.convertAndSend(ScheduledLogMQConfig.def.EXCHANGE,
                BindingEQ.getRoutingKey(ScheduledLogMQConfig.def.KEY), message, m -> {
                    m.getMessageProperties().setHeader("x-delay", messageProperties.getDelay());
                    return m;
                });
        return true;
    }
}
