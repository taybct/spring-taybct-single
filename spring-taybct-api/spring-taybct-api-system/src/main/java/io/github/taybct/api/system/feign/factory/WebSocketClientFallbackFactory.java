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

package io.github.taybct.api.system.feign.factory;

import io.github.taybct.api.system.feign.IWebSocketClient;
import io.github.taybct.tool.core.result.R;
import io.github.taybct.tool.core.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.cloud.openfeign.FallbackFactory;

/**
 *
 * <pre>
 * WebSocket 客户端接口调用失败回调
 * </pre>
 *
 * @author XiJieYin
 * @since 2026/3/25 15:19
 */
@AutoConfiguration
@Slf4j
@ConditionalOnClass({FallbackFactory.class})
public class WebSocketClientFallbackFactory implements FallbackFactory<IWebSocketClient> {
    @Override
    public IWebSocketClient create(Throwable cause) {
        log.error("WebSocket 客户端接口 - IWebSocketClient 调用失败！", cause);
        return new IWebSocketClient() {

            @Override
            public R<?> sendCurrentUserMessage(String message) {
                return getR("发送当前用户消息失败！");
            }

            @Override
            public R<?> sendMessage(String message) {
                return getR("发送消息失败！");
            }

            @Override
            public R<?> sendAllMessage(String message) {
                return getR("发送所有消息失败！");
            }
        };
    }

    private <S> R<S> getR(String message) {
        log.error(message);
        return R.fail(ResultCode.FEIGN_ERROR.getCode(), message);
    }
}
