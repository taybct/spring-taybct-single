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

package io.github.taybct.module.system.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.github.taybct.api.system.domain.SysPermission;
import io.github.taybct.api.system.domain.SysPermissionGroup;
import io.github.taybct.api.system.mapper.SysPermissionGroupMapper;
import io.github.taybct.api.system.mapper.SysPermissionMapper;
import io.github.taybct.module.system.service.ISysPermissionGroupService;
import io.github.taybct.tool.core.bean.service.BaseServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.Collection;

/**
 * @author xijieyin <br> 2022/9/23 9:34
 * @since 1.0.4
 */
@AutoConfiguration
@Service
@RequiredArgsConstructor
public class SysPermissionGroupServiceImpl extends BaseServiceImpl<SysPermissionGroupMapper, SysPermissionGroup>
        implements ISysPermissionGroupService {

    final SysPermissionMapper sysPermissionMapper;

    @Override
    public boolean removeByIds(Collection<?> list) {
        boolean b = super.removeByIds(list);
        if (b) {
            sysPermissionMapper.update(new SysPermission(), Wrappers.<SysPermission>lambdaUpdate().set(SysPermission::getGroupId, null)
                    .in(SysPermission::getGroupId, list));
        }
        return b;
    }

    @Override
    public boolean removeById(Serializable id) {
        boolean b = super.removeById(id);
        if (b) {
            sysPermissionMapper.update(new SysPermission(), Wrappers.<SysPermission>lambdaUpdate().set(SysPermission::getGroupId, null)
                    .eq(SysPermission::getGroupId, id));
        }
        return b;
    }
}
