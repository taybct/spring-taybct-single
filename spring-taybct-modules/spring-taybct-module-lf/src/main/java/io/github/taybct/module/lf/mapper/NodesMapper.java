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

package io.github.taybct.module.lf.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.taybct.module.lf.domain.Nodes;

/**
 * @author admin
 * <br>description 针对表【lf_nodes(流程节点)】的数据库操作Mapper
 * @see Nodes
 * @since 2023-07-03 11:32:23
 */
public interface NodesMapper extends BaseMapper<Nodes> {
    /**
     * 选择性插入
     *
     * @param record 节点集合
     * @return 影响行数
     */
    int insertSelective(Nodes record);
}




