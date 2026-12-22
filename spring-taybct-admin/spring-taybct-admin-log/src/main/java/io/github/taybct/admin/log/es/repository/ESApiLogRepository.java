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

package io.github.taybct.admin.log.es.repository;

import io.github.taybct.admin.log.es.domain.ESApiLog;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

/**
 * es 仓库索引构建，如果需要 es 框架自动创建索引，需要把这个类配置在和 Application 启动类同包或者同包下里面
 *
 * @author xijieyin <br> 2022/8/4 18:55
 * @since 1.0.0
 */
public interface ESApiLogRepository extends ElasticsearchRepository<ESApiLog, Long> {
}
