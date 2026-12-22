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

package io.github.taybct.admin.log.model;

import com.baomidou.mybatisplus.annotation.TableName;
import io.github.taybct.admin.log.domain.ApiLog;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * 安全输入对象，去掉实体类不允许修改的字段，或者说，直接不允许修改某些字段如，创建时间，不能通过接口修改了这个来改变他原来的值
 *
 * @author xijieyin <br> 2022/8/5 9:50
 * @since 1.0.0
 */
@EqualsAndHashCode(callSuper = true)
@TableName(value = "api_log")
@Data
@Schema(description = "接口日志(安全对象)")
public class ApiLogSafeIn extends ApiLog {

    @Serial
    private static final long serialVersionUID = 8998759672796471718L;

    @Override
    public void setCreateTime(LocalDateTime createTime) {
    }

    @Override
    public void setCreateUser(Long createUser) {
    }

}
