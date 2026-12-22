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

import io.github.taybct.tool.core.message.IMessageSendService;
import io.github.taybct.tool.core.message.MessageProperties;
import io.github.taybct.tool.core.mq.BindingEQ;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.lang.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * rabbit mq 自动创建队列配置
 *
 * @author xijieyin <br> 2022/8/5 20:17
 * @since 1.0.0
 */
@AutoConfiguration
@ConditionalOnClass(RabbitTemplate.class)
@Slf4j
public class ScheduledLogMQConfig {

    /**
     * exchange 和 queue 的 key
     */
    public interface def {
        /**
         * 任务调度日志
         */
        String KEY = "SCHEDULED_LOG";
        /**
         * 交换机
         */
        String EXCHANGE = BindingEQ.def.prefix + "." + KEY + "." + BindingEQ.def.exchange;
        /**
         * 队列
         */
        String QUEUE = BindingEQ.def.prefix + "." + KEY + "." + BindingEQ.def.queue;
    }

    /**
     * <pre>
     * 配置队列
     * </pre>
     *
     * @return Queue
     * @author xijieyin
     * @since 2024/9/1 23:46
     */
    @Bean("scheduledLogQueue")
    public Queue scheduledLogQueue() {
        //属性参数 队列名称 是否持久化
        return new Queue(def.QUEUE, true);
    }

    /**
     * <pre>
     * 配置队列交换机
     * </pre>
     *
     * @return CustomExchange
     * @author xijieyin
     * @since 2024/9/1 23:47
     */
    @Bean("scheduledLogCustomExchange")
    public CustomExchange scheduledLogCustomExchange() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-delayed-type", "direct");
        //属性参数 交换机名称 交换机类型 是否持久化 是否自动删除 配置参数
        return new CustomExchange(def.EXCHANGE, "x-delayed-message", true, false, args);
    }

    /**
     * <pre>
     * 队列绑定交换机
     * </pre>
     *
     * @param scheduledLogCustomExchange 交换机
     * @param scheduledLogQueue          队列
     * @return Binding
     * @author xijieyin
     * @since 2024/9/1 23:47
     */
    @Bean("scheduledLogBinding")
    public Binding scheduledLogBinding(@Qualifier("scheduledLogCustomExchange") CustomExchange scheduledLogCustomExchange
            , @Qualifier("scheduledLogQueue") Queue scheduledLogQueue) {
        return BindingBuilder.bind(scheduledLogQueue)
                .to(scheduledLogCustomExchange)
                .with(BindingEQ.getRoutingKey(def.KEY)).noargs();
    }

    /**
     * <pre>
     * 配置消息发送处理器
     * </pre>
     *
     * @param messageProperties 配置
     * @param rabbitTemplate    rabbit mq
     * @return ScheduledLogSendMQHandler
     * @author xijieyin
     * @since 2024/9/1 23:57
     */
    @Bean("scheduledLogSendMQHandler")
    @ConditionalOnMissingBean(ScheduledLogSendMQHandler.class)
    public ScheduledLogSendMQHandler scheduledLogSendMQHandler(MessageProperties messageProperties
            , RabbitTemplate rabbitTemplate
            , @Qualifier("scheduledLogCustomExchange") CustomExchange scheduledLogCustomExchange
            , @Qualifier("scheduledLogQueue") Queue scheduledLogQueue
            , @Qualifier("scheduledLogBinding") Binding scheduledLogBinding
            , @Nullable IMessageSendService messageSendService
            , @Nullable AmqpAdmin amqpAdmin) {
        log.info("\r\n==== 任务调度日志将通过 Rabbit MQ 发送到消费服务器！ \r\n====");
        ScheduledLogSendMQHandler scheduledLogSendMQHandler = new ScheduledLogSendMQHandler(messageProperties, rabbitTemplate);
        if (messageSendService != null) {
            messageSendService.addHandler(scheduledLogSendMQHandler);
        }
        if (amqpAdmin != null) {
            amqpAdmin.declareExchange(scheduledLogCustomExchange);
            amqpAdmin.declareQueue(scheduledLogQueue);
            amqpAdmin.declareBinding(scheduledLogBinding);
        }
        return scheduledLogSendMQHandler;
    }
}
