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

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.github.taybct.api.system.domain.SysUserTenant;
import io.github.taybct.api.system.mapper.SysUserTenantMapper;
import io.github.taybct.module.system.service.ISysUserTenantService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author xijieyin
 */
@AutoConfiguration
@Service
public class SysUserTenantServiceImpl extends ServiceImpl<SysUserTenantMapper, SysUserTenant>
        implements ISysUserTenantService {

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public boolean saveBatch(Collection<SysUserTenant> entityList, Integer primaryBy) {
        if (primaryBy == null) {
            primaryBy = 1;
        }
        // 返回结果
        Optional<SysUserTenant> first = entityList.stream().findFirst();
        // 需要保存的列表
        Set<SysUserTenant> wallSaveSet;
        if (primaryBy.equals(1)) {
            Assert.isTrue(first.isPresent() && first.get().getUserId() != null,
                    "至少要知道是在操作哪个用户，可能要传，例：[{\"userId\":\"xxx\"}]");
            // 先把之前关联的删除
            remove(Wrappers.<SysUserTenant>lambdaQuery().in(SysUserTenant::getUserId,
                    entityList.stream().map(SysUserTenant::getUserId).collect(Collectors.toSet())));
            // 过滤掉没有 tenantId 的关系
            wallSaveSet = entityList.stream().filter(entity ->
                    entity.getTenantId() != null).collect(Collectors.toSet());
        } else {
            Assert.isTrue(first.isPresent() && first.get().getTenantId() != null,
                    "至少要知道是在操作哪个租户，可能要传，例：[{\"tenantId\":\"xxx\"}]");
            // 先把之前关联的删除
            remove(Wrappers.<SysUserTenant>lambdaQuery().in(SysUserTenant::getTenantId,
                    entityList.stream().map(SysUserTenant::getTenantId).collect(Collectors.toSet())));
            // 过滤掉没有 UserId 的关系
            wallSaveSet = entityList.stream().filter(entity ->
                    entity.getUserId() != null).collect(Collectors.toSet());
        }
        // 如果已经没有关联就直接返回了
        if (CollectionUtil.isEmpty(wallSaveSet)) {
            return true;
        }
        // 然后再批量插入
        return super.saveBatch(wallSaveSet);
    }
}




