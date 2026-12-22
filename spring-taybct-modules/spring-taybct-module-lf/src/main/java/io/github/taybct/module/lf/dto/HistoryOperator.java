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

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;

/**
 * 历史记录操作者
 *
 * @author XiJieYin <br> 2023/7/19 12:03
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Schema(description = "历史记录操作者")
@Builder
public class HistoryOperator implements Serializable {
    @Serial
    private static final long serialVersionUID = -647879019573889339L;

    /**
     * 流程发起人 id
     */
    @Schema(description = "流程发起人 id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;
    /**
     * 发起部门
     */
    @Schema(description = "发起部门")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long deptId;
    /**
     * 岗位
     */
    @Schema(description = "岗位")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long postId;
}
