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

package io.github.taybct.module.lf.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.github.taybct.module.lf.domain.Edges;

import java.util.Collection;
import java.util.List;

/**
 * @author admin
 * <br>description 针对表【lf_edges(流程连线表)】的数据库操作Service
 * @since 2023-07-03 11:32:23
 */
public interface IEdgesService extends IService<Edges> {
    /**
     * 批量保存连线
     *
     * @param records 集合
     * @return boolean
     */
    boolean insertBatchSelective(Collection<Edges> records);

    /**
     * 根据源 id 查询线
     *
     * @param sourceId 源 id
     * @return list
     */
    List<Edges> selectBySourceId(String sourceId);

    /**
     * 根据源和目标 id 查询连线
     *
     * @param sourceId 源 id
     * @param targetId 目标 id
     * @return list
     */
    Edges selectBySourceAndTargetId(String sourceId, String targetId);
}
