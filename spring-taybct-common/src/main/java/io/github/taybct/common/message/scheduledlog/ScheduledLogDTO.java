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

import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.github.taybct.tool.core.message.Message;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;

/**
 * <pre>
 * 任务调度日志
 * </pre>
 *
 * @author XiJieYin
 * @since 2024/9/1 00:59
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScheduledLogDTO implements Message {

    @Serial
    private static final long serialVersionUID = -3422463190806171503L;

    private JSONObject payload;

    @Override
    @JsonIgnore
    public String getPayload() {
        return payload.toJSONString(JSONWriter.Feature.WriteMapNullValue);
    }
}
