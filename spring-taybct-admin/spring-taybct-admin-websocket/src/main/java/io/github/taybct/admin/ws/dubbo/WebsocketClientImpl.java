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

package io.github.taybct.admin.ws.dubbo;

import com.alibaba.fastjson2.JSONObject;
import io.github.taybct.admin.ws.handle.WebSocketHandler;
import io.github.taybct.api.system.feign.IWebSocketClient;
import io.github.taybct.tool.core.result.R;
import io.github.taybct.tool.core.websocket.support.WSR;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.AutoConfiguration;

/**
 * <pre>
 * 消息通知接口实现
 * </pre>
 *
 * @author XiJieYin
 * @since 2025/8/21 18:11
 */
@RequiredArgsConstructor
@AutoConfiguration
public class WebsocketClientImpl implements IWebSocketClient {

    final WebSocketHandler webSocketHandler;

    @Override
    public R<?> sendCurrentUserMessage(String message) {
        return webSocketHandler.sendCurrentUserMessage(message) ? R.ok("发送成功") : R.fail("发送失败");
    }

    @Override
    public R<?> sendMessage(String message) {
        WSR<?> wsr = JSONObject.parseObject(message, WSR.class);
        return webSocketHandler.sendMessage(wsr) ? R.ok("发送成功") : R.fail("发送失败");
    }

    @Override
    public R<?> sendAllMessage(String message) {
        WSR<?> wsr = JSONObject.parseObject(message, WSR.class);
        return webSocketHandler.sendAllMessage(wsr) ? R.ok("发送成功") : R.fail("发送失败");
    }
}
