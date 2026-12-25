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



import com.baomidou.mybatisplus.core.metadata.IPage;
import io.github.taybct.api.system.domain.SysRole;
import io.github.taybct.api.system.dto.SysRoleQueryDTO;
import io.github.taybct.common.constants.ServeConstants;
import io.github.taybct.module.system.service.ISysRoleService;
import io.github.taybct.tool.core.annotation.ApiLog;
import io.github.taybct.tool.core.annotation.ApiVersion;
import io.github.taybct.tool.core.annotation.WebLog;
import io.github.taybct.tool.core.bean.controller.BaseController;
import io.github.taybct.tool.core.constant.OperateType;
import io.github.taybct.tool.core.mybatis.support.SqlPageParams;
import io.github.taybct.tool.core.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/**
 * 系统角色相关接口
 *
 * @author xijieyin <br> 2022/8/5 21:20
 * @see SysRole
 * @see ISysRoleService
 * @since 1.0.0
 */
@Tag(name = "系统角色相关接口")
@RequestMapping(ServeConstants.CONTEXT_PATH_SYSTEM + "{version}/role")
@ApiVersion
@RestController
@RequiredArgsConstructor
public class SysRoleController implements BaseController<SysRole, ISysRoleService> {

    /**
     * 将 sort 仅用于分页排序，避免绑定到查询条件。
     */
    @InitBinder("sysRoleQueryDTO")
    public void initQueryBinder(WebDataBinder binder) {
        binder.setDisallowedFields("sort");
    }

    final ISysRoleService sysRoleService;

    @Override
    public ISysRoleService getBaseService() {
        return sysRoleService;
    }

    /**
     * 获取角色列表（过滤出只有当前登录角色拥有的）
     *
     * @param dto {@literal 请求参数}
     * @return {@code R<List<SysUserRole>>}
     * @author xijieyin
     */
    @Operation(summary = "获取角色列表（过滤出只有当前登录角色拥有的）")
    @GetMapping("listFilterRole")
    @WebLog
    public R<List<SysRole>> listFilterRole(@NotNull SysRole dto) {
        return R.data(getBaseService().listFilterRole(dto));
    }

    @Operation(summary = "获取分页")
    @GetMapping("page")
    @WebLog
    public R<IPage<? extends SysRole>> page(@ParameterObject SysRoleQueryDTO dto, @ParameterObject SqlPageParams pagination) {
        return R.data(getBaseService().queryPage(dto, pagination));
    }

    @Operation(summary = "获取列表")
    @GetMapping("list")
    @WebLog
    public R<List<? extends SysRole>> list(@ParameterObject SysRoleQueryDTO dto, @ParameterObject SqlPageParams pagination) {
        return R.data(getBaseService().queryList(dto, pagination));
    }

    @Operation(summary = "根据 id 查看详情")
    @GetMapping("{id}")
    @WebLog
    @Override
    public R<? extends SysRole> detail(@NotNull @PathVariable Long id) {
        return BaseController.super.detail(id);
    }

    @Operation(summary = "新增对象")
    @PostMapping
    @WebLog
    @ApiLog(title = "新增对象", description = "新增一条记录，并且在新增成功后返回这个新增的对象，这个对象会带着生成的 id 一起返回", type = OperateType.INSERT)
    @Override
    public R<? extends SysRole> add(@Valid @NotNull @RequestBody SysRole domain) {
        return BaseController.super.add(domain);
    }

    @Operation(summary = "根据 id 更新全部字段")
    @RequestMapping(method = {RequestMethod.PUT, RequestMethod.PATCH})
    @WebLog
    @ApiLog(title = "根据 id 更新全部字段", description = "根据 id 更新全部字段", type = OperateType.UPDATE)
    @Override
    public R<? extends SysRole> updateAllField(@Valid @NotNull @RequestBody SysRole domain) {
        return BaseController.super.updateAllField(domain);
    }

    @Operation(summary = "根据 id 删除记录")
    @DeleteMapping("{id}")
    @WebLog
    @ApiLog(title = "根据 id 删除记录", description = "根据 id 删除记录", type = OperateType.DELETE)
    @Override
    public R<? extends SysRole> delete(@PathVariable Long id) {
        return BaseController.super.delete(id);
    }

    @Operation(summary = "根据 id 批量删除记录")
    @DeleteMapping("batch")
    @WebLog
    @ApiLog(title = "根据 id 批量删除记录", description = "根据 id 批量删除记录", type = OperateType.DELETE)
    @Override
    public R<? extends SysRole> deleteBatch(@RequestParam Set<Long> id) {
        return BaseController.super.deleteBatch(id);
    }

}
