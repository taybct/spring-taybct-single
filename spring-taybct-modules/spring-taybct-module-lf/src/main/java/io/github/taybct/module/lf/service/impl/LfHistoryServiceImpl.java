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

package io.github.taybct.module.lf.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.github.taybct.module.lf.domain.History;
import io.github.taybct.module.lf.domain.Nodes;
import io.github.taybct.module.lf.dto.HistoryListQueryDTO;
import io.github.taybct.module.lf.dto.HistoryOperator;
import io.github.taybct.module.lf.mapper.HistoryMapper;
import io.github.taybct.module.lf.service.ILfHistoryService;
import io.github.taybct.module.lf.vo.HistoryListVO;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author admin
 * <br>description 针对表【lf_history(流程历史)】的数据库操作Service实现
 * @since 2023-07-03 11:32:23
 */
@AutoConfiguration
@Service
public class LfHistoryServiceImpl extends ServiceImpl<HistoryMapper, History>
        implements ILfHistoryService {

    @Override
    public History save(HistoryOperator operator
            , Nodes nodes
            , String action) {
        History h = new History();
        h.setData(nodes.getProperties());
        h.setAction(action);
        h.setNodeId(nodes.getId());
        if (operator != null) {
            h.setUserId(operator.getUserId());
            h.setDeptId(operator.getDeptId());
            h.setPostId(operator.getPostId());
        }
        h.setProcessId(nodes.getProcessId());
        h.setNodeType(nodes.getType());
        super.save(h);
        return h;
    }

    @Override
    public List<HistoryListVO> historyList(HistoryListQueryDTO dto) {
        return getBaseMapper().historyList(dto);
    }

}




