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
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.taybct.api.system.domain.SysPermission;
import io.github.taybct.api.system.domain.SysRolePermission;
import io.github.taybct.api.system.mapper.SysPermissionMapper;
import io.github.taybct.api.system.tool.PermissionsValidityCheckTool;
import io.github.taybct.api.system.vo.PermissionGroupVO;
import io.github.taybct.api.system.vo.PermissionVO;
import io.github.taybct.module.system.service.ISysPermissionService;
import io.github.taybct.module.system.service.ISysRolePermissionService;
import io.github.taybct.tool.core.bean.service.BaseServiceImpl;
import io.github.taybct.tool.core.mybatis.support.SqlPageParams;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author xijieyin
 */
@AutoConfiguration
@Service
@RequiredArgsConstructor
public class SysPermissionServiceImpl extends BaseServiceImpl<SysPermissionMapper, SysPermission>
        implements ISysPermissionService {

    final ISysRolePermissionService sysRolePermissionService;

    @Override
    public boolean save(SysPermission entity) {
        PermissionsValidityCheckTool.checkOperateOnlineRoot(() -> securityUtil);
        return super.save(entity);
    }

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public boolean saveBatch(Collection<SysPermission> entityList) {
        PermissionsValidityCheckTool.checkOperateOnlineRoot(() -> securityUtil);
        boolean result = false;
        try {
            Optional<SysPermission> first = entityList.stream().findFirst();
            Assert.isTrue(first.isPresent() && first.get().getMenuId() != null,
                    "至少要知道是在操作哪个菜单，可能要传，例：[{\"menuId\":\"xxx\"}]");
            // 这次更新或者新增的列表里面的 id
            Set<Long> updateIds = entityList.stream().map(SysPermission::getId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            // 然后把不在这次更新或者新增的列表里面的 id 的权限删除
            removeByIds(
                    // 先查询到菜单所有的关联的权限
                    list(Wrappers.<SysPermission>lambdaQuery()
                            .in(SysPermission::getMenuId,
                                    entityList.stream()
                                            .map(SysPermission::getMenuId)
                                            .collect(Collectors.toSet()))
                    ).stream()
                            .map(SysPermission::getId)
                            .filter(id -> !updateIds.contains(id))
                            .collect(Collectors.toSet())
            );
            Set<SysPermission> wallSaveSet = entityList.stream().filter(sp -> sp.getUrlPerm() != null).collect(Collectors.toSet());
            // 如果已经没有关联就直接返回了
            if (CollectionUtil.isEmpty(wallSaveSet)) {
                // 如果只有一个元素，而且是没有权限的，说明是要清除所有的菜单关联
                return true;
            }
            return (result = super.saveOrUpdateBatch(wallSaveSet));
        } finally {
            if (result) {
                // 删除权限与角色的关联之后初始化权限角色配置
                sysRolePermissionService.iniConfig();
            }
        }
    }

    @Override
    public boolean updateBatchById(Collection<SysPermission> entityList) {
        PermissionsValidityCheckTool.checkOperateOnlineRoot(() -> securityUtil);
        boolean result = false;
        try {
            return (result = super.updateBatchById(entityList));
        } finally {
            if (result) {
                // 删除权限与角色的关联之后初始化权限角色配置
                sysRolePermissionService.iniConfig();
            }
        }
    }

    @Override
    public boolean updateById(SysPermission entity) {
        PermissionsValidityCheckTool.checkOperateOnlineRoot(() -> securityUtil);
        boolean result = false;
        try {
            return (result = update(Wrappers.<SysPermission>lambdaUpdate()
                    .set(SysPermission::getUrlPerm, entity.getUrlPerm())
                    .set(SysPermission::getBtnPerm, entity.getBtnPerm())
                    .set(SysPermission::getGroupId, entity.getGroupId())
                    .set(SysPermission::getName, entity.getName())
                    .set(SysPermission::getMenuId, entity.getMenuId())
                    .eq(SysPermission::getId, entity.getId())));
        } finally {
            if (result) {
                // 删除权限与角色的关联之后初始化权限角色配置
                sysRolePermissionService.iniConfig();
            }
        }
    }

    @Override
    public boolean removeByIds(Collection<?> idList) {
        PermissionsValidityCheckTool.checkOperateOnlineRoot(() -> securityUtil);
        boolean result = false;
        try {
            return (result = super.removeByIds(idList));
        } finally {
            if (result) {
                // 删除权限的同时删除权限与角色的关联
                sysRolePermissionService.remove(Wrappers.<SysRolePermission>lambdaQuery().in(SysRolePermission::getPermissionId, idList));
                // 删除权限与角色的关联之后初始化权限角色配置
                sysRolePermissionService.iniConfig();
            }
        }
    }

    @Override
    public boolean removeById(Serializable id) {
        PermissionsValidityCheckTool.checkOperateOnlineRoot(() -> securityUtil);
        boolean result = false;
        try {
            return (result = super.removeById(id));
        } finally {
            if (result) {
                // 删除权限的同时删除权限与角色的关联
                sysRolePermissionService.remove(Wrappers.<SysRolePermission>lambdaQuery().eq(SysRolePermission::getPermissionId, id));
                // 删除权限与角色的关联之后初始化权限角色配置
                sysRolePermissionService.iniConfig();
            }
        }
    }

    @Override
    public List<PermissionVO> listWithMenu(SysPermission dto) {
        JSONObject params = JSONObject.parseObject(JSONObject.toJSONString(dto));
        params.remove("expansion");
        authoritiesFilter(params);
        return getBaseMapper().selectListVO(params).stream().peek(permissionVO -> {
            permissionVO.setMenuName(Optional.ofNullable(permissionVO.getMenuName()).orElse("未分组"));
            permissionVO.setMenuId(Optional.ofNullable(permissionVO.getMenuId()).orElse(-1L));
        }).collect(Collectors.toList());
    }

    @Override
    public List<PermissionGroupVO> listGroupWithMenu(SysPermission dto) {
        JSONObject params = JSONObject.parseObject(JSONObject.toJSONString(dto));
        params.remove("expansion");
        authoritiesFilter(params);
        List<PermissionGroupVO> groupVOList = new ArrayList<>();
        getBaseMapper().selectListVO(params).forEach(permissionVO -> {
            Long groupId = Optional.ofNullable(permissionVO.getGroupId()).orElse(-1L);
            String groupName = Optional.ofNullable(permissionVO.getGroupName()).orElse("未分组");
            PermissionGroupVO permissionGroupVO = groupVOList.stream().filter(vo -> vo.getGroupId().equals(groupId))
                    .findFirst().orElseGet(() -> {
                        PermissionGroupVO groupVO = new PermissionGroupVO();
                        groupVO.setId(groupId);
                        groupVO.setGroupId(groupId);
                        groupVO.setName(groupName);
                        groupVO.setGroupName(groupName);
                        groupVO.setPermissionVOS(new LinkedHashSet<>());
                        groupVOList.add(groupVO);
                        return groupVO;
                    });
            permissionGroupVO.getPermissionVOS().add(permissionVO);
        });
        return groupVOList;
    }

    @Override
    public IPage<PermissionVO> pageWithMenu(Map<String, Object> sqlPageParams) {
        SqlPageParams pageParams = SqlPageParams.of(sqlPageParams).allowedSort(PermissionVO.class);
        Page<PermissionVO> page = pageParams.genPage();
        SysPermission dto = JSONObject.parseObject(JSONObject.toJSONString(sqlPageParams), SysPermission.class);
        JSONObject params = JSONObject.parseObject(JSONObject.toJSONString(dto));
        params.remove("expansion");
        authoritiesFilter(params);
        return getBaseMapper().selectPageVo(page, params);
    }

}




