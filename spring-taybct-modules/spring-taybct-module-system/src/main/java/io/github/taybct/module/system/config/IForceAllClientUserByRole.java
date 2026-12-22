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

package io.github.taybct.module.system.config;

import java.util.Collection;
import java.util.function.BiConsumer;

/**
 * 根据角色掉线所有用户，并且，可以自定义该如何处理角色相关的用户掉线问题，这里会传掉线信息和角色 Id 集合过去
 *
 * @author XiJieYin <br> 2023/6/19 15:05
 */
@FunctionalInterface
public interface IForceAllClientUserByRole extends BiConsumer<String, Collection<Long>> {
}
