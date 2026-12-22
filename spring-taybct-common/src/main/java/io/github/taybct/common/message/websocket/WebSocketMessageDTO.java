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

import com.alibaba.fastjson2.JSONObject;
import io.github.taybct.tool.core.message.Message;
import io.github.taybct.tool.core.websocket.support.WSR;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * <pre>
 * websocket 消息 DTO
 * </pre>
 *
 * @author XiJieYin
 * @since 2025/10/31 17:13
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WebSocketMessageDTO implements Message {

    private WSR<?> message;

    private boolean realTime = true;

    @Serial
    private static final long serialVersionUID = 884236285493169019L;

    @Override
    public Serializable getOriginalData() {
        return this.message;
    }

    @Override
    public boolean getRealTime() {
        return this.realTime;
    }

    @Override
    public String getPayload() {
        return JSONObject.toJSONString(this.message);
    }
}
