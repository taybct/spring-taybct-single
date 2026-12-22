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
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.github.taybct.module.lf.domain.Edges;
import io.github.taybct.module.lf.domain.Nodes;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serial;

/**
 * 流程节点提交 DTO
 */
@EqualsAndHashCode(callSuper = true)
@TableName(value = "lf_nodes")
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Schema(description = "流程节点提交 DTO")
public class NodesSubmitDTO extends Nodes {

    @TableField(exist = false)
    @Serial
    private static final long serialVersionUID = -7736973053195778901L;

    /**
     * 待办 id
     */
    @Schema(description = "待办 id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long todoId;
    /**
     * 哪个节点连接的当前节点
     */
    @Schema(description = "哪个线连接的当前节点")
    private Edges edges;
    /**
     * 上一个节点的 id
     */
    @Schema(description = "上一个节点的 id")
    private String lastNodesId;
    /**
     * 处理的部门
     */
    @Schema(description = "处理的部门")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long deptId;
    /**
     * 处理的岗位
     */
    @Schema(description = "处理的岗位")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long postId;

}
