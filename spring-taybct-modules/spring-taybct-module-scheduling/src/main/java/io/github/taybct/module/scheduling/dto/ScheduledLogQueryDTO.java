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

package io.github.taybct.module.scheduling.dto;

import io.github.taybct.module.scheduling.domain.ScheduledLog;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * 调度日志
 * scheduled_log
 *
 * @author xijieyin
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScheduledLogQueryDTO extends ScheduledLog {

    @Schema(description = "任务 key")
    private String key;
    /**
     * 开始时间
     */
    @Schema(description = "开始时间")
    private LocalDateTime timeBegin;
    /**
     * 结束时间
     */
    @Schema(description = "结束时间")
    private LocalDateTime timeEnd;

    @Serial
    private static final long serialVersionUID = 3148758681520911718L;
}