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

package io.github.taybct.api.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.taybct.api.system.domain.SysOauth2Client;

/**
 * 针对表【sys_oauth2_client(客户端)】的数据库操作Mapper
 *
 * @author xijieyin <br> 2022/8/5 21:48
 * @see SysOauth2Client
 * @since 1.0.0
 */
public interface SysOauth2ClientMapper extends BaseMapper<SysOauth2Client> {

}
