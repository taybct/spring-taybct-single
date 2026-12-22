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

package io.github.taybct.module.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.github.taybct.api.system.domain.SysRoleMenu;
import io.github.taybct.api.system.vo.SysRoleMenuVO;
import io.github.taybct.common.constants.ServeConstants;
import io.github.taybct.module.system.service.ISysRoleMenuService;
import io.github.taybct.tool.core.annotation.ApiLog;
import io.github.taybct.tool.core.annotation.ApiVersion;
import io.github.taybct.tool.core.constant.OperateType;
import io.github.taybct.tool.core.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色菜单相关接口
 *
 * @author xijieyin <br> 2022/8/5 21:20
 * @see SysRoleMenu
 * @since 1.0.0
 */
@RestController
@Tag(name = "角色菜单相关接口")
@RequestMapping(ServeConstants.CONTEXT_PATH_SYSTEM + "{version}/roleMenu")
@ApiVersion
@RequiredArgsConstructor
public class RoleMenuController {

    final ISysRoleMenuService sysRoleMenuService;

    public ISysRoleMenuService getSysRoleMenuService() {
        return sysRoleMenuService;
    }

    /**
     * 获取列表
     *
     * @param dto 请求参数
     * @return {@code R<List < SysRoleMenu>>}
     * @author xijieyin <br> 2022/8/5 21:21
     * @since 1.0.0
     */
    @Operation(summary = "获取列表")
    @GetMapping("list")
    public R<List<SysRoleMenu>> list(SysRoleMenu dto) {
        return R.data(getSysRoleMenuService().list(new QueryWrapper<>(dto)));
    }

    /**
     * 获取列表（带角色菜单详细信息）
     *
     * @param dto 请求参数
     * @return {@code R<List < SysRoleMenuVO>>}
     * @author xijieyin <br> 2022/8/5 21:21
     * @since 1.0.0
     */
    @Operation(summary = "获取列表（带角色菜单详细信息）")
    @GetMapping("listVO")
    public R<List<SysRoleMenuVO>> listVO(@NotNull SysRoleMenu dto) {
        return R.data(getSysRoleMenuService().list(dto));
    }

    /**
     * 批量保存对象
     *
     * @param domains   请求参数
     * @param primaryBy 根据哪个对象来操作，1是根据角色，其他是根据菜单
     * @return {@code R<List < SysRoleMenu>>}
     * @author xijieyin <br> 2022/8/5 21:21
     * @since 1.0.0
     */
    @Operation(summary = "批量保存对象")
    @PostMapping("batch")
    @ApiLog(title = "批量保存对象", description = "批量保存对象，并且在新增成功后一起返回", type = OperateType.INSERT
            , isSaveRequestData = false, isSaveResultData = false)
    @Parameter(name = "primaryBy", description = "根据哪个对象来操作，1是根据角色，其他是根据菜单")
    public R<List<SysRoleMenu>> saveBatch(@Valid @NotNull @RequestBody List<SysRoleMenu> domains, @RequestParam Integer primaryBy) {
        return getSysRoleMenuService().saveBatch(domains, primaryBy) ? R.data(domains)
                : R.fail(String.format("批量保存%s失败！", "角色关联菜单"));
    }
}




