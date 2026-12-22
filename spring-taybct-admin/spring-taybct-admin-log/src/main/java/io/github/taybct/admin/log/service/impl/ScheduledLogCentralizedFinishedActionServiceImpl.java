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

package io.github.taybct.admin.log.service.impl;

import io.github.taybct.tool.scheduledlogcentralized.entity.ScheduledLogCentralized;
import io.github.taybct.tool.scheduledlogcentralized.service.IScheduledLogCentralizedFinishedActionService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Collection;

@AutoConfiguration
@Service
@Async
public class ScheduledLogCentralizedFinishedActionServiceImpl implements IScheduledLogCentralizedFinishedActionService {
    @Override
    public void afterFailedCollections(Collection<ScheduledLogCentralized> scheduledLogCentralizeds) {
        if (this.isFail(scheduledLogCentralizeds)) {}
    }

    @Override
    public void afterFailed(ScheduledLogCentralized scheduledLogCentralized) {
        if (this.isFail(scheduledLogCentralized)) {}
    }

    @Override
    public void afterSuccessedCollections(Collection<ScheduledLogCentralized> scheduledLogCentralizeds) {
        if (this.isSuccess(scheduledLogCentralizeds)) {}
    }

    @Override
    public void afterSuccessed(ScheduledLogCentralized scheduledLogCentralized) {
        if (this.isSuccess(scheduledLogCentralized)) {}
    }
}
