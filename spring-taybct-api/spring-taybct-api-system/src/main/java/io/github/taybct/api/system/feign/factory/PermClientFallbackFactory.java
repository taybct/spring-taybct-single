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

package io.github.taybct.api.system.feign.factory;

import io.github.taybct.api.system.feign.IPermClient;
import io.github.taybct.tool.core.result.R;
import io.github.taybct.tool.core.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.cloud.openfeign.FallbackFactory;

/**
 * 权限接口调用失败回调
 *
 * @author xijieyin <br> 2022/8/5 10:10
 * @since 1.0.0
 */
@AutoConfiguration
@Slf4j
@ConditionalOnClass({FallbackFactory.class})
public class PermClientFallbackFactory implements FallbackFactory<IPermClient> {

    @Override
    public IPermClient create(Throwable cause) {
        log.error("系统模块 - PermClient 调用失败！", cause);
        return () -> {
            log.error("初始化权限配置接口调用失败！");
            return R.fail(ResultCode.FEIGN_ERROR.getCode(), "初始化权限配置接口调用失败！");
        };
    }
}
