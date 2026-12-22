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

package io.github.taybct.module.lf.beans;

import io.github.taybct.module.lf.api.ProcessAutoDealHandler;
import io.github.taybct.module.lf.domain.Edges;
import io.github.taybct.module.lf.domain.History;
import io.github.taybct.module.lf.domain.Nodes;
import io.github.taybct.module.lf.domain.Process;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;

/**
 * <pre>
 * 结束后自动归档数据
 * </pre>
 *
 * @author XiJieYin
 * @since 2025/9/3 16:11
 */
@AutoConfiguration("flowAutoArchived")
@Slf4j
@RequiredArgsConstructor
public class FlowAutoArchived implements ProcessAutoDealHandler {
    @Override
    public boolean apply(History history, Process process, Edges edges, Nodes nodes) {
        // TODO 保存业务数据，可以根据 JSONObject formData = ProcessUtil.getJSONObject(process.getFormData()); 来获取到所有的表单数据（包含历史循环提交数据）
        log.warn("保存业务数据，可以根据 JSONObject formData = ProcessUtil.getJSONObject(process.getFormData()); 来获取到所有的表单数据（包含历史循环提交数据）");
        return true;
    }
}
