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

package io.github.taybct.module.lf.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import io.github.taybct.module.lf.domain.Nodes;
import io.github.taybct.module.lf.domain.Process;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serial;

/**
 * 新建流程 DTO
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Schema(description = "流程管理")
public class ProcessNewDTO extends Process {

    @TableField(exist = false)
    @Serial
    private static final long serialVersionUID = -6839720519371984133L;

    /**
     * 开始节点的属性数据，新建流程，是从第一个开始节点开始的，这里一般会传开始节点的属性数据
     */
    @NotNull(message = "开始节点和属性数据")
    @Schema(description = "开始节点和属性数据")
    private Nodes startNodes;

}
