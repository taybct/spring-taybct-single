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

package io.github.taybct.api.system.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.impl.StringCollectionSerializer;
import io.github.taybct.api.system.domain.SysUser;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.util.List;

/**
 * 当前登录用户的信息
 *
 * @author xijieyin <br> 2022/8/5 10:19
 * @since 1.0.0
 */
@Schema(description = "当前登录用户的信息")
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class UserInfoVO extends SysUser {

    @Serial
    private static final long serialVersionUID = 1645215662147498564L;
    /**
     * 用户角色编码集合 ["ADMIN","NORMAL","LEADER"...]
     */
    @Schema(description = "拥有的角色列表")
    private List<String> roles;
    /**
     * 部门id集合
     */
    @Schema(description = "部门id集合")
    @JsonSerialize(using = StringCollectionSerializer.class)
    private List<Long> deptIds;

    /**
     * 要求修改密码的时间间隔(单位：月)
     */
    @Schema(description = "要求修改密码的时间间隔(单位：月)")
    private Long passwdRequire;
}
