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

package io.github.taybct.module.system.handle.def;

import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter;
import io.github.taybct.api.system.domain.SysOauth2Client;
import io.github.taybct.common.constants.ServeConstants;
import io.github.taybct.module.system.handle.AuthServeClientHandle;
import io.github.taybct.tool.core.exception.def.BaseException;
import io.github.taybct.tool.core.result.R;
import io.github.taybct.tool.core.util.HttpClientUtil;
import lombok.RequiredArgsConstructor;
import org.apache.hc.core5.http.Header;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;

import java.util.List;

/**
 * 鉴权客户端处理 Fieng 实现
 *
 * @author xijieyin <br> 2023/3/7 下午8:56
 */
@AutoConfiguration
@RequiredArgsConstructor
@ConditionalOnClass(DiscoveryClient.class)
@ConditionalOnMissingBean(AuthServeClientHandle.class)
public class AuthServeClientFeignHandle implements AuthServeClientHandle {

    final DiscoveryClient discoveryClient;

    @Value("${" + ServeConstants.SERVE + "." + ServeConstants.AUTH + ".service-id: taybct-auth}")
    private String authServiceId;

    @Override
    public boolean save(SysOauth2Client client) {
        List<ServiceInstance> instances = discoveryClient.getInstances(authServiceId);
        for (ServiceInstance instance : instances) {
            String s = HttpClientUtil.doRequestJson("http://" + instance.getHost() + ":" + instance.getPort() + "/registeredClient"
                    , new Header[]{}
                    , HttpClientUtil::Post
                    , JSONObject.toJSONString(client, JSONWriter.Feature.WriteMapNullValue));
            R r = JSONObject.parseObject(s, R.class);
            if (r.isOk()) {
                return true;
            }
        }
        throw new BaseException("鉴权服务器客户端信息保存失败!");
    }
}
