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

package io.github.taybct.api.system.dto.route;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serial;
import java.io.Serializable;

/**
 *
 * <pre>
 * 路由计数结果
 * </pre>
 *
 * @param name 路由名
 * @param total 计数量
 * @param userId 需要通知的用户 ID 一般是当前登录用户 ID
 * @author XiJieYin
 * @since 2026/1/27 17:15
 */
@Schema(description = "路由计数结果")
public record RouteCountResult<T extends Number>(
        @Schema(description = "路由名")
        String name,
        @Schema(description = "计数量")
        T total,
        @Schema(description = "需要通知的用户 ID 一般是当前登录用户 ID")
        Long userId) implements Serializable {

    @Serial
    private static final long serialVersionUID = -5606493263756508336L;

}
