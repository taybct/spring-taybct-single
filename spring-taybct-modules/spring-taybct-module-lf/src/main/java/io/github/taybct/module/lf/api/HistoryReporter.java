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

package io.github.taybct.module.lf.api;

import io.github.taybct.module.lf.domain.Nodes;
import io.github.taybct.module.lf.dto.HistoryOperator;

/**
 * 历史记录
 *
 * @author XiJieYin <br> 2023/7/14 11:17
 */
public interface HistoryReporter {
    /**
     * 记录流程历史记录
     *
     * @param operator 操作人
     * @param nodes    节点信息
     * @param action   动作
     */
    void accept(HistoryOperator operator, Nodes nodes, String action);
}
