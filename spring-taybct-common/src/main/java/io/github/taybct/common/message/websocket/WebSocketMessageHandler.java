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

package io.github.taybct.common.message.websocket;

import io.github.taybct.common.constants.TypeConstant;
import io.github.taybct.tool.core.message.IMessageSendHandler;
import io.github.taybct.tool.core.message.MessageType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;

/**
 * <pre>
 * websocket 消息处理器
 * </pre>
 *
 * @author XiJieYin
 * @since 2025/11/1 10:25
 */
@Slf4j
@RequiredArgsConstructor
public class WebSocketMessageHandler implements IMessageSendHandler {

    final WebSocketMessageApi webSocketMessageApi;

    @Override
    @NonNull
    public MessageType getMessageType() {
        return TypeConstant.WEBSOCKET_MESSAGE;
    }

//    @Override
//    public boolean sendOriginal(Serializable data) {
//        if (data instanceof WSR<?> message) {
//            webSocketMessageApi.send(message);
//        }
//        return true;
//    }

    @Override
    public boolean send(String message) {
        try {
            webSocketMessageApi.sendMessage(message);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return true;
    }
}
