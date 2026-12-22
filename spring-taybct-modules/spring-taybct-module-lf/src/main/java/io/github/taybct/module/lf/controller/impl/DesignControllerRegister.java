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

package io.github.taybct.module.lf.controller.impl;

import io.github.taybct.module.lf.controller.IDesignController;
import io.github.taybct.module.lf.domain.DesignPermissions;
import io.github.taybct.module.lf.service.IDesignPermissionsService;
import io.github.taybct.module.lf.service.IDesignService;
import io.github.taybct.tool.core.annotation.ApiLog;
import io.github.taybct.tool.core.annotation.WebLog;
import io.github.taybct.tool.core.constant.OperateType;
import io.github.taybct.tool.core.request.SqlQueryParams;
import io.github.taybct.tool.core.result.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author XiJieYin <br> 2023/7/25 16:34
 */
@Deprecated(since = "3.5.3")
public class DesignControllerRegister implements IDesignController {

    @Autowired(required = false)
    protected IDesignPermissionsService designPermissionsService;
    @Autowired(required = false)
    protected IDesignService designService;

    public IDesignPermissionsService getDesignPermissionsService() {
        return designPermissionsService;
    }

    @Override
    public IDesignService getBaseService() {
        return designService;
    }

    @WebLog
    @ApiLog(title = "分享流程图操作"
            , description = "把操作流程图的权限分享分配给其他用户或者指定的部门的所有人", type = OperateType.INSERT)
    @Override
    public R<List<DesignPermissions>> shareDesign(@RequestBody List<DesignPermissions> list) {
        return getDesignPermissionsService().shareDesign(list) ? R.ok() : R.fail("操作失败！");
    }

    @WebLog
    @Override
    public R<List<DesignPermissions>> getPermissions(@PathVariable Long designId, SqlQueryParams sqlQueryParams) {
        //return R.data(getDesignPermissionsService().getPermissions(designId, null, sqlQueryParams));
        // do nothing
        return null;
    }

}
