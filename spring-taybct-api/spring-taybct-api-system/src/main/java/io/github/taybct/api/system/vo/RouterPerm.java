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

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 路由权限列表
 *
 * @author xijieyin <br> 2022/8/5 10:16
 * @since 1.0.0
 */
@Data
public class RouterPerm implements Serializable {
    @Serial
    private static final long serialVersionUID = 8342593364127403353L;
    /**
     * 主键id
     */
    private Long id;
    /**
     * 菜单 id
     */
    private Long menuId;
    /**
     * 权限名
     */
    private String name;
    /**
     * url 访问权限
     */
    private String urlPerm;
    /**
     * 按钮权限
     */
    private String btnPerm;
}
