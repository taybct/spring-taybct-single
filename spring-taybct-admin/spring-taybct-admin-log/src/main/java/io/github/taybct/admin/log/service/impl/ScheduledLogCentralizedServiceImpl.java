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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.github.taybct.admin.log.mapper.ScheduledLogCentralizedMapper;
import io.github.taybct.admin.log.service.IScheduledLogCentralizedService;
import io.github.taybct.tool.scheduledlogcentralized.dto.ScheduledLogCentralizedQueryDTO;
import io.github.taybct.tool.scheduledlogcentralized.entity.ScheduledLogCentralized;
import io.github.taybct.tool.core.mybatis.support.SqlPageParams;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@AutoConfiguration
@Service
@RequiredArgsConstructor
public class ScheduledLogCentralizedServiceImpl extends ServiceImpl<ScheduledLogCentralizedMapper, ScheduledLogCentralized>
        implements IScheduledLogCentralizedService {

    @Override
    public Page<ScheduledLogCentralized> getPage(SqlPageParams sqlPageParams, ScheduledLogCentralizedQueryDTO queryParams) {
        sqlPageParams.allowedSort(ScheduledLogCentralized.class);
        Page<ScheduledLogCentralized> pageParams = sqlPageParams.genPage();
        Long total = baseMapper.pageDataCount(queryParams);
        if (total > 0) {
            List<ScheduledLogCentralized> pageData = baseMapper.getPageData(queryParams,
                    Optional.of(pageParams.getCurrent()).map(c -> (c - 1) * pageParams.getSize()).orElse(null),
                    pageParams.getSize());
            pageParams.setRecords(pageData);
            pageParams.setTotal(total);
        }
        return pageParams;
    }
}




