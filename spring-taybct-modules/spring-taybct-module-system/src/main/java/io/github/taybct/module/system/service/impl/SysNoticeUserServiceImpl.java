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

package io.github.taybct.module.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.github.taybct.api.system.domain.SysNoticeUser;
import io.github.taybct.api.system.mapper.SysNoticeUserMapper;
import io.github.taybct.module.system.service.ISysNoticeUserService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.stereotype.Service;

/**
 * 针对表【sys_notice_user(通知用户关联表)】的数据库操作Service实现
 *
 * @author xijieyin <br> 2022/10/10 15:47
 * @since 1.0.5
 */
@AutoConfiguration
@Service
public class SysNoticeUserServiceImpl extends ServiceImpl<SysNoticeUserMapper, SysNoticeUser>
        implements ISysNoticeUserService {

}




