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

package io.github.taybct.module.lf.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.github.taybct.module.lf.domain.Nodes;
import io.github.taybct.module.lf.domain.PresentProcess;

/**
 * @author admin
 * <br>description 针对表【lf_present_process(当前正在进行的流程)】的数据库操作Service
 * @since 2023-07-03 11:32:23
 */
public interface IPresentProcessService extends IService<PresentProcess> {
    /**
     * 保存当前节点信息
     *
     * @param nodes 节点信息
     * @return boolean
     */
    boolean save(Nodes nodes);

}
