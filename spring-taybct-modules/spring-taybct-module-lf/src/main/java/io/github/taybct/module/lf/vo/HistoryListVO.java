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

package io.github.taybct.module.lf.vo;

import io.github.taybct.module.lf.domain.History;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serial;

/**
 * 流程历史 VO 类
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Schema(description = "流程历史 VO 类")
public class HistoryListVO extends History {

    @Serial
    private static final long serialVersionUID = 8200129443366216365L;

    /**
     * 操作用户昵称
     */
    @Schema(description = "操作用户昵称")
    private String userName;
    /**
     * 操作者部门名称
     */
    @Schema(description = "操作者部门名称")
    private String deptName;
    /**
     * 用户头像
     */
    @Schema(description = "用户头像")
    private String avatar;

}
