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

package io.github.taybct.module.lf.beans;

import io.github.taybct.module.lf.api.ProcessAutoDealHandler;
import io.github.taybct.module.lf.constants.TodoListStatus;
import io.github.taybct.module.lf.constants.TodoStatus;
import io.github.taybct.module.lf.domain.*;
import io.github.taybct.module.lf.domain.Process;
import io.github.taybct.module.lf.enums.TodoType;
import io.github.taybct.module.lf.service.ITodoService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;

/**
 * <pre>
 * 成功后的 beans
 * </pre>
 *
 * @author XiJieYin
 * @since 2025/9/12 17:56
 */
@AutoConfiguration("flowProcessAutoDealSuccess")
@Slf4j
@RequiredArgsConstructor
public class ProcessAutoDealSuccess implements ProcessAutoDealHandler {

    @Resource
    private ITodoService todoService;

    @Override
    public boolean apply(History history, Process process, Edges edges, Nodes nodes) {
        if (todoService != null) {
            // 给流程发起人发送一个驳回的待办
            Todo e = new Todo();
            e.setNodeId(nodes.getId());
            e.setUserId(process.getUserId());
            e.setProcessId(process.getId());
            // 设置当前用户处理已办
            e.setStatus(TodoListStatus.TODO);
            e.setType(process.getType());
            e.setTodoStatus(TodoStatus.TO_BE_READ);
            e.setTodoType(TodoType.Code.CC);
            e.setDesignId(process.getDesignId());
            todoService.save(e);
        }
        return false;
    }
}
