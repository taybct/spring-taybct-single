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

package io.github.taybct.auth.controller;

import io.github.taybct.api.system.domain.SysOauth2Client;
import io.github.taybct.auth.service.IRegisteredService;
import io.github.taybct.common.constants.ServeConstants;
import io.github.taybct.tool.core.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author xijieyin <br> 2023/1/3 17:27
 */
@AutoConfiguration
@RestController
@RequiredArgsConstructor
@Tag(name = "客户端注册控制器")
@RequestMapping(ServeConstants.CONTEXT_PATH_AUTH)
public class RegisteredController {

    final IRegisteredService registeredService;

    @Operation(summary = "客户端保存/更新")
    @PostMapping("registeredClient")
    public R<?> save(@RequestBody @NotNull SysOauth2Client sysOauth2Client) {
        return R.data(registeredService.save(sysOauth2Client));
    }

}
