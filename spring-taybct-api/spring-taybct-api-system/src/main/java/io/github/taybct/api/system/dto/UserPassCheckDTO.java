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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户有效性校验 DTO
 *
 * @author XiJieYin <br> 2023/8/1 17:35
 */
@Data
@Schema(description = "用户有效性校验 DTO")
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class UserPassCheckDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 4449967948469150249L;


    /**
     * 修改的时候如果有用户 id
     */
    @Schema(description = "修改的时候如果有用户 id")
    private Long id;

    /**
     * 登录用户名
     */
    @Schema(description = "用户名（登录用户名）")
    private String username;

    /**
     * 电话
     */
    @Schema(description = "电话")
    private String phone;

    /**
     * 邮箱
     */
    @Schema(description = "邮箱")
    private String email;

}
