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

package io.github.taybct.common.constants;

import cn.hutool.core.lang.UUID;
import io.github.taybct.common.message.scheduledlog.ScheduledLogDTO;
import io.github.taybct.common.message.sysfile.FileSendDTO;
import io.github.taybct.common.message.websocket.WebSocketMessageDTO;
import io.github.taybct.tool.core.message.MessageType;

/**
 * <pre>
 * 消息类型
 * </pre>
 *
 * @author XiJieYin
 * @since 2024/9/1 23:08
 */
public interface TypeConstant {

    /**
     * 文件关联消息类型
     */
    MessageType SYS_FILE_LINK = new MessageType(FileSendDTO.class, "SYS_FILE_LINK-", UUID.fastUUID().toString(true), ".json");
    /**
     * 任务调度日志消息
     */
    MessageType SCHEDULED_LOG = new MessageType(ScheduledLogDTO.class, "SCHEDULED_LOG-", UUID.fastUUID().toString(true), ".json");
    /**
     * websocket 消息
     */
    MessageType WEBSOCKET_MESSAGE = new MessageType(WebSocketMessageDTO.class, "WEBSOCKET_MESSAGE-", UUID.fastUUID().toString(true), ".json");
}
