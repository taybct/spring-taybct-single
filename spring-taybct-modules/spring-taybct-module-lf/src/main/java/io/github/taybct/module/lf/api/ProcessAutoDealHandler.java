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

import io.github.taybct.module.lf.domain.Edges;
import io.github.taybct.module.lf.domain.History;
import io.github.taybct.module.lf.domain.Nodes;
import io.github.taybct.module.lf.domain.Process;

/**
 * 流程自动处理类，传流程信息和连线及节点信息，自动处理业务，返回是否处理成功
 *
 * @author XiJieYin <br> 2023/7/13 14:40
 */
public interface ProcessAutoDealHandler {

    /**
     * 处理业务
     *
     * @param history 用于区分是第几次处理当前的节点
     * @param process 流程信息
     * @param edges   连线信息
     * @param nodes   连线连到的节点信息
     * @return boolean
     */
    boolean apply(History history, Process process, Edges edges, Nodes nodes);
}
