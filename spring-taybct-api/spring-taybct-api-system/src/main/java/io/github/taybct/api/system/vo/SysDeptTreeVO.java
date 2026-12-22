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

import io.github.taybct.api.system.domain.SysDept;
import io.github.taybct.tool.core.util.tree.TreeUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.List;

/**
 * 部门树
 *
 * @author XiJieYin <br> 2023/6/8 14:40
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
public class SysDeptTreeVO extends SysDept implements Serializable, TreeUtil.Tree<SysDeptTreeVO> {

    private static final long serialVersionUID = -2763939599364941603L;

    @Override
    public Serializable getParentId() {
        return getPid();
    }

    /**
     * 子集菜单
     */
    private List<SysDeptTreeVO> children;

}
