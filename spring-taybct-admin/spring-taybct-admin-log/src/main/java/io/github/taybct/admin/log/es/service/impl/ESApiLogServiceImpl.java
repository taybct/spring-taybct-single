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

package io.github.taybct.admin.log.es.service.impl;

import io.github.taybct.admin.log.es.domain.ESApiLog;
import io.github.taybct.admin.log.es.service.IESApiLogService;
import io.github.taybct.tool.core.es.service.impl.ESServiceImpl;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.stereotype.Service;

/**
 * 日志管理 es 查询实现
 *
 * @author xijieyin <br> 2022/8/4 19:08
 * @since 1.0.0
 */
@AutoConfiguration
@Service
@ConditionalOnClass(ElasticsearchTemplate.class)
public class ESApiLogServiceImpl extends ESServiceImpl<ESApiLog> implements IESApiLogService {
}
