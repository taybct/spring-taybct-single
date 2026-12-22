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

package io.github.taybct.module.system.support.route;

import io.github.taybct.api.system.dto.route.RouteCountResult;

import java.util.Collection;
import java.util.function.BiConsumer;

/**
 *
 * <pre>
 * 消息通知处理器
 * </pre>
 *
 * @author XiJieYin
 * @since 2026/1/27 17:08
 */
public interface NoticeHandler<T extends Number> extends BiConsumer<Collection<RouteCountResult<T>>, Long> {
}
