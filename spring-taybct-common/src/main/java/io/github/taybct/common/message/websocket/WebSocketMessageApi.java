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

import io.github.taybct.tool.core.result.R;

/**
 * <pre>
 * websocket 消息 api
 * </pre>
 *
 * @author XiJieYin
 * @since 2025/10/31 17:08
 */
public interface WebSocketMessageApi {

    /**
     * 发送当前用户消息
     *
     * @param message 消息内容
     */
    R<?> sendCurrentUserMessage(String message);

    /**
     * 发送简单消息
     *
     * @param message 消息内容
     */
    R<?> sendMessage(String message);

    /**
     * 发送所有用户消息
     *
     * @param message 消息内容
     */
    R<?> sendAllMessage(String message);
}
