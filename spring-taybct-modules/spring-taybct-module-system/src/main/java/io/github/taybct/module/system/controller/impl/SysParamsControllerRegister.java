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

package io.github.taybct.module.system.controller.impl;

import io.github.taybct.api.system.domain.SysParams;
import io.github.taybct.module.system.controller.ISysParamsController;
import io.github.taybct.module.system.service.ISysParamsService;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 系统参数相关接口
 *
 * @author xijieyin <br> 2022/8/5 21:31
 * @see SysParams
 * @see ISysParamsService
 * @since 1.0.0
 */
@Deprecated(since = "3.5.3")
public class SysParamsControllerRegister implements ISysParamsController {

    @Autowired(required = false)
    protected ISysParamsService sysParamsService;

    @Override
    public ISysParamsService getBaseService() {
        return sysParamsService;
    }
}
