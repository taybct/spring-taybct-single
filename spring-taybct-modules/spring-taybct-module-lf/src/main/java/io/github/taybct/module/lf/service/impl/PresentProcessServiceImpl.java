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

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.github.taybct.module.lf.domain.Nodes;
import io.github.taybct.module.lf.domain.PresentProcess;
import io.github.taybct.module.lf.mapper.PresentProcessMapper;
import io.github.taybct.module.lf.service.IPresentProcessService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author admin
 * <br>description 针对表【lf_present_process(当前正在进行的流程)】的数据库操作Service实现
 * @since 2023-07-03 11:32:23
 */
@AutoConfiguration
@Service
public class PresentProcessServiceImpl extends ServiceImpl<PresentProcessMapper, PresentProcess>
        implements IPresentProcessService {

    @Override
    @Transactional
    public boolean save(Nodes nodes) {
        // 先删除流程之前的节点信息
        super.remove(Wrappers.<PresentProcess>lambdaQuery().eq(PresentProcess::getProcessId, nodes.getProcessId()));
        PresentProcess pp = new PresentProcess();
        pp.setNodeType(nodes.getType());
        pp.setNodeId(nodes.getId());
        pp.setProcessId(nodes.getProcessId());
        // 再保存当前节点
        return super.save(pp);
    }
}




