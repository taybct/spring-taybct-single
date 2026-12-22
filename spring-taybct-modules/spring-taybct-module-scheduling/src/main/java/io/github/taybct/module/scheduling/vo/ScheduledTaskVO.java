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

package io.github.taybct.module.scheduling.vo;

import io.github.taybct.module.scheduling.domain.ScheduledTask;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serial;

/**
 * 调度任务
 * scheduled_task
 *
 * @author xijieyin
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "调度任务扩展")
public class ScheduledTaskVO extends ScheduledTask {

    @Serial
    private static final long serialVersionUID = 8331617525918609877L;
    /**
     * 当前是否已启动 1 已启动 0 未启动
     */
    @Schema(description = "当前是否已启动 1 已启动 0 未启动")
    private Integer startFlag;

}