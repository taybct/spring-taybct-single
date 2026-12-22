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

package io.github.taybct.module.lf.controller;

import io.github.taybct.module.lf.domain.Nodes;
import io.github.taybct.tool.core.annotation.ApiVersion;
import io.github.taybct.tool.core.annotation.RestControllerRegister;
import io.github.taybct.tool.core.annotation.WebLog;
import io.github.taybct.tool.core.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 流程节点控制器
 *
 * @author XiJieYin <br> 2023/7/19 11:30
 */
@Tag(name = "流程节点控制器")
@RestControllerRegister("{version}/nodes")
@ApiVersion
@Deprecated(since = "3.5.3")
public interface INodesController {

    @Operation(summary = "流程节点详情")
    @GetMapping("{id}")
    @Parameter(name = "id", description = "节点 id", required = true, in = ParameterIn.PATH)
    @WebLog
    R<Nodes> detail(@PathVariable String id);

}
