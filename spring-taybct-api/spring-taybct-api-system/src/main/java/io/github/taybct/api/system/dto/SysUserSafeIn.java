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

package io.github.taybct.api.system.dto;

import com.baomidou.mybatisplus.annotation.TableName;
import io.github.taybct.api.system.domain.SysUser;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 用户安全输入对象
 *
 * @author xijieyin <br> 2022/8/5 10:08
 * @since 1.0.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "用户安全输入对象")
public class SysUserSafeIn extends SysUser {

    @Serial
    private static final long serialVersionUID = 5691577743118994807L;

    @Override
    public void setUsername(String username) {
        // 用户名是不能直接改的
        super.setUsername(null);
    }

    @Override
    public String getUsername() {
        return null;
    }

    @Override
    public void setPassword(String password) {
        // 不允许直接修改密码
        super.setPassword(null);
    }

    @Override
    public String getPassword() {
        return null;
    }
}
