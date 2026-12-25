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
import io.github.taybct.api.system.domain.SysNotice;
import io.github.taybct.api.system.dto.SysNoticeDTO;
import io.github.taybct.api.system.dto.SysNoticeFilterDTO;
import io.github.taybct.api.system.vo.SysNoticeVO;
import io.github.taybct.common.constants.ServeConstants;
import io.github.taybct.module.system.service.ISysNoticeService;
import io.github.taybct.tool.core.annotation.ApiLog;
import io.github.taybct.tool.core.annotation.ApiVersion;
import io.github.taybct.tool.core.annotation.WebLog;
import io.github.taybct.tool.core.bean.controller.BaseController;
import io.github.taybct.tool.core.constant.OperateType;
import io.github.taybct.tool.core.mybatis.support.SqlPageParams;
import io.github.taybct.tool.core.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * 消息通知相关接口
 *
 * @author xijieyin <br> 2022/10/10 15:32
 * @since 1.0.5
 */
@Tag(name = "消息通知相关接口")
@RequestMapping(ServeConstants.CONTEXT_PATH_SYSTEM + "{version}/notice")
@ApiVersion
@RestController
@RequiredArgsConstructor
public class SysNoticeController implements BaseController<SysNotice, ISysNoticeService> {

    final ISysNoticeService sysNoticeService;

    @Override
    public ISysNoticeService getBaseService() {
        return sysNoticeService;
    }

    /**
     * 用户通知消息分页
     *
     * @param dto 查询条件
     * @param pagination 分页参数
     * @return {@code R<IPage<? extends T>>} 分页信息
     * @author xijieyin <br> 2022/10/10 16:50
     * @since 1.0.5
     */
    @Operation(summary = "用户通知消息分页")
    @GetMapping("userNoticesPage")
    @Parameters({
            @Parameter(name = "title", description = "标题搜索", required = true, in = ParameterIn.QUERY),
            @Parameter(name = "createTime_ge", description = "创建时间范围开始", required = true, in = ParameterIn.QUERY),
            @Parameter(name = "createTime_le", description = "创建时间范围结束", required = true, in = ParameterIn.QUERY),
    })
    @WebLog
    public R<IPage<SysNoticeVO>> userNoticesPage(@ParameterObject SysNoticeFilterDTO dto, @ParameterObject SqlPageParams pagination) {
        return R.data(getBaseService().userNoticesPage(dto, pagination));
    }

    /**
     * 新增消息通知
     *
     * @param dto 数据传输对象
     * @return {@code R<SysNotice>} 把新增成功的消息通知返回，包含自动生成的 id
     * @author xijieyin <br> 2022/10/11 14:07
     * @see SysNoticeDTO
     * @since 1.0.5
     */
    @Operation(summary = "新增消息通知")
    @PostMapping("relatedNotices")
    @WebLog
    @ApiLog(title = "新增消息通知", description = "新增一条记录，并且在新增成功后返回这个新增的对象，这个对象会带着生成的 id 一起返回", type = OperateType.INSERT)
    public R<SysNotice> addRelatedNotices(@Valid @NotNull @RequestBody SysNoticeDTO dto) {
        return getBaseService().addRelatedNotices(dto.getSysNotice(), dto.getNoticeUsers()) ? R.data(dto.getSysNotice()) : R.fail(String.format("新增%s失败！", getResource()));
    }

    /**
     * 批量修改用户消息通知状态
     *
     * @param status    状态
     * @param noticeIds 消息 id
     * @return R 操作返回结果
     * @author xijieyin <br> 2022/10/11 13:43
     * @since 1.0.5
     */
    @Operation(summary = "批量修改用户消息通知状态")
    @PatchMapping("userNotices/{status}")
    @WebLog
    @ApiLog(title = "批量修改用户消息通知状态", description = "批量修改用户消息通知状态", type = OperateType.UPDATE, isSaveRequestData = false, isSaveResultData = false)
    @Parameters({
            @Parameter(name = "status", description = "[状态(0不可见 1 已读 2待办)]不能为空", required = true, in = ParameterIn.PATH),
            @Parameter(name = "noticeIds", description = "通知消息id集合", required = true, in = ParameterIn.DEFAULT)
    })
    public R<?> updateUserNotices(@Valid @NotNull @PathVariable Integer status, @Valid @NotNull @RequestBody Collection<Long> noticeIds) {
        return getBaseService().updateUserNotices(status, noticeIds) ? R.ok(String.format("操作%s成功！", getResource())) : R.fail(String.format("操作%s失败！", getResource()));
    }

    @Operation(summary = "消除消息通知（全部改为已读）")
    @DeleteMapping("clean")
    @WebLog
    @ApiLog(title = "消除消息（全部改为已读）", description = "消除消息（全部改为已读）", type = OperateType.DELETE, isSaveRequestData = false, isSaveResultData = false)
    public R<?> clean() {
        return getBaseService().clean() ? R.ok(String.format("操作%s成功！", getResource())) : R.fail(String.format("操作%s失败！", getResource()));
    }
}
