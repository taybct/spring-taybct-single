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

import io.github.taybct.api.system.domain.SysMenu;
import io.github.taybct.tool.core.util.tree.TreeUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.util.ArrayList;
import java.util.List;

/**
 * 菜单列表
 *
 * @author xijieyin <br> 2022/8/5 10:17
 * @since 1.0.0
 */
@Schema(description = "菜单列表")
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class SysMenuVO extends SysMenu implements TreeUtil.Tree<SysMenuVO> {

    @Serial
    private static final long serialVersionUID = 7577197144305024800L;
    @Schema(description = "是否有子级")
    Boolean hasChildren;

    /**
     * 是否被选中
     */
    Boolean checked = false;

    /**
     * 子集
     */
    List<SysMenuVO> children = new ArrayList<>();

    @Override
    public void setChildren(List<SysMenuVO> children) {
        this.children = children;
    }

}
