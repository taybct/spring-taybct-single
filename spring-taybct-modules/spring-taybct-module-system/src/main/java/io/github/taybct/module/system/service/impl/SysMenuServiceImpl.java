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

import cn.hutool.core.convert.Convert;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.github.taybct.api.system.domain.SysMenu;
import io.github.taybct.api.system.domain.SysRoleMenu;
import io.github.taybct.api.system.dto.SysMenuQueryDTO;
import io.github.taybct.api.system.dto.route.RouteCountConfig;
import io.github.taybct.api.system.mapper.SysMenuMapper;
import io.github.taybct.api.system.mapper.SysRoleMenuMapper;
import io.github.taybct.api.system.vo.RouterPerm;
import io.github.taybct.api.system.vo.RouterVO;
import io.github.taybct.api.system.vo.SysMenuVO;
import io.github.taybct.common.constants.CacheConstants;
import io.github.taybct.module.system.service.ISysMenuService;
import io.github.taybct.module.system.support.route.RouteCounter;
import io.github.taybct.tool.core.bean.service.BaseServiceImpl;
import io.github.taybct.tool.core.constant.ISysParamsObtainService;
import io.github.taybct.tool.core.exception.def.BaseException;
import io.github.taybct.tool.core.mybatis.support.SqlPageParams;
import io.github.taybct.tool.core.result.ResultCode;
import io.github.taybct.tool.core.util.MyBatisUtil;
import io.github.taybct.tool.core.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * @author xijieyin
 */
@AutoConfiguration
@Service
@Slf4j
@RequiredArgsConstructor
public class SysMenuServiceImpl extends BaseServiceImpl<SysMenuMapper, SysMenu>
        implements ISysMenuService {

    final SysRoleMenuMapper sysRoleMenuMapper;

    final ISysParamsObtainService sysParamsObtainService;

    @Override
    public List<SysMenuVO> list(Map<String, Object> sqlPageParams) {
        String pageOrder = SqlPageParams.of(sqlPageParams).allowedSort(SysMenuVO.class).getPageOrder();
        Set<String> authorities = checkAuthorities();
        SysMenuQueryDTO dto = JSONObject.parseObject(JSONObject.toJSONString(sqlPageParams), SysMenuQueryDTO.class);
        // 编辑的时候回显，需要反查这个树回来
        Long permCheckId = Convert.convert(Long.class, dto.getPermCheckId(), -1L);
        SysMenu sysMenu;
        // 所有的父级的 id ，用于做过滤
        Set<Long> parentIds;
        JSONObject params = JSONObject.parseObject(JSONObject.toJSONString(dto));
        params.remove("permCheckId");
        params.remove("expansion");
        if (permCheckId != null && permCheckId > 0 && (sysMenu = getBaseMapper().selectById(permCheckId)) != null) {
            // 根据选中的父级菜单的 id 获取到父级菜单
            parentIds = getParentTree(sysMenu.getParentId(), Long.valueOf(sysParamsObtainService.get(CacheConstants.Params.MENU_LAYOUT)));
            parentIds.add(sysMenu.getParentId());
        } else {
            parentIds = Collections.emptySet();
        }
        return getBaseMapper().listByRoleCode(MyBatisUtil.humpToUnderline(params), pageOrder, authorities, checkRoot())
                .stream()
                // 只有和
                .peek(m -> m.setChecked(parentIds.contains(m.getId())))
                .collect(Collectors.toList());
    }

    /**
     * 获取到所有的父级（树）
     *
     * @param checkParentId 选中的父级的 id
     * @param topParentId   顶级父级 id 默认0
     */
    private Set<Long> getParentTree(Long checkParentId, Long topParentId) {
        Set<Long> all = new LinkedHashSet<>();
        SysMenu sysMenu = getBaseMapper().selectOne(Wrappers.<SysMenu>lambdaQuery()
                .select(SysMenu::getParentId)
                .eq(SysMenu::getId, checkParentId));
        if (sysMenu != null) {
            all.add(sysMenu.getParentId());
        }
        if (!checkParentId.equals(topParentId)) {
            // 如果不是顶级就继续往上找
            all.addAll(getParentTree(sysMenu.getParentId(), topParentId));
        }
        // 如果已经是顶级就直接返回所有
        return all;
    }


    @Override
    public List<RouterVO> loadRouterByRoleCode() {
        Set<String> authorities = checkAuthorities();
        List<RouterVO> routerVOS = getBaseMapper().loadRouterByRoleCode(authorities, checkRoot());
        final Long userId = securityUtil.getLoginUser().getUserId();
        // 找出有配置了 routeCountConfig 的路由，然后去统计他们的数量
        List<RouteCountConfig> countList = routerVOS.stream()
                .map(RouterVO::getProps)
                .filter(StringUtil::isNotBlank)
                .map(JSONObject::parseObject)
                .filter(propsObject -> propsObject.containsKey(RouteCounter.Constant.ROUTE_COUNT_KEY))
                .map(propsObject -> propsObject.getJSONObject(RouteCounter.Constant.ROUTE_COUNT_KEY))
                .map(routeCountConfig -> {
                    routeCountConfig.put(RouteCounter.Constant.USER_ID_KEY, userId);
                    return routeCountConfig.toJavaObject(RouteCountConfig.class);
                })
                .toList();
        RouteCounter.count(countList);
        return routerVOS;
    }

    @Override
    public Set<RouterPerm> loadPermByRoleCode() {
        Set<String> authorities = checkAuthorities();
        return getBaseMapper().loadPermByRoleCode(authorities, checkRoot());
    }

    @Override
    public boolean removeById(Serializable id) {
        return removeById(id, serializable -> {
            // 判断是否有子级菜单
            if (getBaseMapper().selectCount(Wrappers.<SysMenu>lambdaQuery().eq(SysMenu::getParentId, serializable)) > 0) {
                throw new BaseException("该菜单下还有其他菜单，不允许直接删除父级菜单！");
            }
            // 判断是否还有关联角色
            if (sysRoleMenuMapper.selectCount(Wrappers.<SysRoleMenu>lambdaQuery()
                    .eq(SysRoleMenu::getMenuId, serializable)
                    .exists("select id from sys_role where id = sys_role_menu.role_id and is_deleted = 0")) > 0) {
                throw new BaseException("有角色正在使用当前菜单，不允许直接删除！");
            }
            //TODO 判断是否有关联用户，需要清除 token，这个要去到角色管理去做
            //
            return true;
        });
    }

    /**
     * 删除菜单
     *
     * @param id        菜单 id
     * @param predicate 断言判断是否具备删除菜单的条件
     */
    public boolean removeById(Serializable id, Predicate<Serializable> predicate) {
        if (predicate.test(id)) {
            return super.removeById(id);
        }
        throw new BaseException(ResultCode.ERROR, "删除菜单失败！");
    }
}




