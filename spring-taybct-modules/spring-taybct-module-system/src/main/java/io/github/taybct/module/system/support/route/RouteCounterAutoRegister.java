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

package io.github.taybct.module.system.support.route;

import io.github.taybct.api.system.feign.IWebSocketClient;
import io.github.taybct.common.constants.CacheConstants;
import io.github.taybct.module.system.service.ISysRoleService;
import io.github.taybct.module.system.service.ISysUserService;
import io.github.taybct.module.system.support.route.def.WebSocketNoticeHandler;
import io.github.taybct.tool.core.constant.ISysParamsObtainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.AutoConfiguration;

/**
 *
 * <pre>
 * 路由计数自动注册
 * </pre>
 *
 * @author XiJieYin
 * @since 2026/1/27 16:21
 */
@AutoConfiguration
@Slf4j
@RequiredArgsConstructor
public class RouteCounterAutoRegister implements ApplicationRunner {

    final ISysUserService sysUserService;
    final ISysRoleService sysRoleService;
    final ISysParamsObtainService sysParamsObtainService;
    final IWebSocketClient webSocketClient;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 获取消息通知延时
        RouteCounter.DEFAULT_DELAY = sysParamsObtainService.getObject(CacheConstants.Params.ROUTE_AUTO_NOTICE_DELAY, Long.class, 5000L);
        // 先注册消息通知处理器（统计完结果之后怎么发送通知到调用端）
        RouteCounter.register(new WebSocketNoticeHandler(webSocketClient));

        // 注册路由统计处理器, 多个路由就注册多个处理器
        RouteCounter.<Long>register("user", config -> sysUserService.count());
        RouteCounter.<Long>register("role", config -> sysRoleService.count());
    }

}
