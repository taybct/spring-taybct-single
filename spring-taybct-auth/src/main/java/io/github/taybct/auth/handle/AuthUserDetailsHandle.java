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

package io.github.taybct.auth.handle;

import com.alibaba.fastjson2.JSONObject;
import io.github.taybct.api.system.dto.OAuth2UserDTO;
import io.github.taybct.api.system.feign.IUserClient;
import io.github.taybct.auth.security.handle.IUserDetailsHandle;
import io.github.taybct.common.constants.CacheConstants;
import io.github.taybct.tool.core.annotation.CacheTimeOut;
import io.github.taybct.tool.core.result.R;
import org.springframework.boot.system.JavaVersion;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.core.task.TaskExecutor;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

public class AuthUserDetailsHandle implements IUserDetailsHandle {

    private final IUserClient userClient;

    /**
     * 任务执行器
     */
    Supplier<TaskExecutor> executor = ()->{
        SimpleAsyncTaskExecutor simpleAsyncTaskExecutor = new SimpleAsyncTaskExecutor("authUserTask");
        // 如果是 JDK 21 可以设置 true 来开启虚拟线程，如果是 JDK 17 以下，需要设置成 false
        simpleAsyncTaskExecutor.setVirtualThreads(JavaVersion.getJavaVersion().isEqualOrNewerThan(JavaVersion.TWENTY_ONE));
        return simpleAsyncTaskExecutor;
    };

    public AuthUserDetailsHandle(IUserClient userClient) {
        this.userClient = userClient;
    }

    /**
     * 这里设置成 5 分钟的缓存，是因为 code 鉴权模式下的 code 管理时间是 5 分钟
     *
     * @param username 用户名
     * @return 用户信息
     */
    @Override
    @CacheTimeOut(cacheName = CacheConstants.OAuth.USERNAME, key = "#username", timeout = 5L, timeUnit = TimeUnit.MINUTES)
    public OAuth2UserDTO getUserByUsername(String username) {
        R<OAuth2UserDTO> dto = userClient.getUserByUsername(username);
        if (dto.isOk() && dto.hasData()) {
            return dto.getData();
        }
        return null;
    }

    @Override
    public OAuth2UserDTO getUserByPhone(String phone) {
        R<OAuth2UserDTO> dto = userClient.getUserByPhone(phone);
        if (dto.isOk() && dto.hasData()) {
            return dto.getData();
        }
        return null;
    }

    @Override
    public OAuth2UserDTO getUserByOpenid(String openid) {
        R<OAuth2UserDTO> dto = userClient.getUserByOpenid(openid);
        if (dto.isOk() && dto.hasData()) {
            return dto.getData();
        }
        return null;
    }

    @Override
    public boolean login(JSONObject dto) {
        executor.get().execute(() -> userClient.login(dto));
        return true;
    }

    @Override
    public boolean logoff(JSONObject dto) {
        executor.get().execute(() -> userClient.logoff(dto));
        return true;
    }

    @Override
    public OAuth2UserDTO addWechatUser(JSONObject dto) {
        R<OAuth2UserDTO> oAuth2UserDTOR = userClient.addWechatUser(dto);
        if (oAuth2UserDTOR.isOk()) {
            return oAuth2UserDTOR.getData();
        }
        return null;
    }
}
