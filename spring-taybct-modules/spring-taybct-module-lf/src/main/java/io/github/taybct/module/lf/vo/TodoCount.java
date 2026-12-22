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

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;

/**
 * 待办统计
 *
 * @author XiJieYin <br> 2023/7/19 15:01
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Schema(description = "待办统计")
public class TodoCount implements Serializable {

    @Serial
    private static final long serialVersionUID = -2243285972051108221L;

    /**
     * key
     */
    @Schema(description = "key")
    private Object key;
    /**
     * 数量
     */
    @Schema(description = "数量")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long count;

}
