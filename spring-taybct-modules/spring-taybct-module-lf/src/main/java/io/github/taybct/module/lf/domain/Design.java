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

package io.github.taybct.module.lf.domain;

import com.baomidou.mybatisplus.annotation.SqlCondition;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.github.taybct.module.lf.constants.ProcessType;
import io.github.taybct.tool.core.annotation.TableFieldDefault;
import io.github.taybct.tool.core.annotation.TableFieldJSON;
import io.github.taybct.tool.core.bean.DeleteLogicEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serial;

/**
 * 流程图设计
 * lf_design
 */
@EqualsAndHashCode(callSuper = true)
@TableName(value = "lf_design")
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Schema(description = "流程图设计")
public class Design extends DeleteLogicEntity<Long, Long> {

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 2340545827439654755L;

    /**
     * 名称
     */
    @Schema(description = "名称")
    @TableField(condition = SqlCondition.LIKE)
    private String name;

    /**
     * 状态(0未发布，1已经发布)
     */
    @Schema(description = "状态(0未发布，1已经发布)")
    @TableFieldDefault("0")
    private Byte status;

    /**
     * 备注说明
     */
    @Schema(description = "备注说明")
    private String description;

    /**
     * 数据
     */
    @Schema(description = "数据")
    @TableFieldJSON
    private Object data;

    /**
     * 流程类型（字典项 lf_process_type）
     */
    @Schema(description = "流程类型（字典项 lf_process_type）")
    @TableFieldDefault(ProcessType.NORMAL)
    private String type;

    /**
     * 图标
     */
    @Schema(description = "图标")
    private String icon;
    /**
     * 最后版本号
     */
    @Schema(description = "最后版本号")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long lastVersion;

}