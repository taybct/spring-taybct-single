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

package io.github.taybct.module.system.dubbo;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.github.taybct.api.system.domain.SysOauth2Client;
import io.github.taybct.api.system.dto.OAuth2ClientDTO;
import io.github.taybct.api.system.feign.IOauth2Client;
import io.github.taybct.module.system.service.ISysOauth2ClientService;
import io.github.taybct.tool.core.exception.def.BaseException;
import io.github.taybct.tool.core.result.R;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.ConfigCenterConfig;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;

import java.util.Optional;

/**
 * Dubbo 实现
 *
 * @author xijieyin <br> 2023/1/6 10:07
 */
@DubboService(protocol = "dubbo")
@RequiredArgsConstructor
@AutoConfiguration
@ConditionalOnClass(ConfigCenterConfig.class)
public class Oauth2ClientImpl implements IOauth2Client {

    final ISysOauth2ClientService sysOauth2ClientService;

    @Override
    public R<OAuth2ClientDTO> getOauth2ClientById(String clientId) {
        return Optional.ofNullable(sysOauth2ClientService.getOne(
                        Wrappers.<SysOauth2Client>lambdaQuery().eq(SysOauth2Client::getClientId, clientId)))
                .map(client -> R.data(BeanUtil.copyProperties(client, OAuth2ClientDTO.class)))
                .orElseThrow(() -> new BaseException(String.format("未查询到客户端[%s]", clientId)));
    }

}
