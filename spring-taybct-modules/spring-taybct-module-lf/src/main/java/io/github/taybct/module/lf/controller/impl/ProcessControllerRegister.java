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

package io.github.taybct.module.lf.controller.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.github.taybct.module.lf.controller.IProcessController;
import io.github.taybct.module.lf.domain.Process;
import io.github.taybct.module.lf.dto.NodesSubmitDTO;
import io.github.taybct.module.lf.dto.ProcessNewDTO;
import io.github.taybct.module.lf.dto.TodoListQueryDTO;
import io.github.taybct.module.lf.dto.UserRequestListQueryDTO;
import io.github.taybct.module.lf.service.*;
import io.github.taybct.module.lf.vo.ProcessListVO;
import io.github.taybct.module.lf.vo.TodoListCountVO;
import io.github.taybct.module.lf.vo.UnOperator;
import io.github.taybct.tool.core.request.SqlQueryParams;
import io.github.taybct.tool.core.result.R;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Set;

/**
 * @author XiJieYin <br> 2023/7/25 16:36
 */
@Deprecated(since = "3.5.3")
public class ProcessControllerRegister implements IProcessController {
    @Autowired(required = false)
    protected IProcessService processService;
    @Autowired(required = false)
    protected INodesService nodesService;
    @Autowired(required = false)
    protected IEdgesService edgesService;
    @Autowired(required = false)
    protected IPresentProcessService presentProcessService;
    @Autowired(required = false)
    protected ILfHistoryService lfHistoryService;
    @Autowired(required = false)
    protected ITodoService todoService;

    public IProcessService getProcessService() {
        return processService;
    }

    public INodesService getNodesService() {
        return nodesService;
    }

    public IEdgesService getEdgesService() {
        return edgesService;
    }

    public IPresentProcessService getPresentProcessService() {
        return presentProcessService;
    }

    public ILfHistoryService getLfHistoryService() {
        return lfHistoryService;
    }

    public ITodoService getTodoService() {
        return todoService;
    }

    @Override
    public R<?> newProcess(@RequestBody @Valid @NotNull ProcessNewDTO process) {
        return getProcessService().newProcess(process
                , this::getNodesService
                , this::getEdgesService
                , this::getLfHistoryService
                , this::getPresentProcessService
                , this::getTodoService) ? R.ok() : R.fail("创建申请失败！");
    }

    @Override
    public R<TodoListCountVO> todoListCount(@PathVariable Byte status) {
        return R.data(getTodoService().todoListCount(status));
    }

    @Override
    public R<IPage<ProcessListVO>> todoList(@RequestBody TodoListQueryDTO dto, SqlQueryParams sqlQueryParams) {
        //return R.data(getTodoService().todoList(dto, sqlQueryParams));
        // do nothing
        return null;
    }

    @Override
    public R<List<UnOperator>> queryUnOperators(@RequestBody Set<Long> processIdSet) {
        return R.data(getTodoService().queryUnOperators(processIdSet));
    }

    @Override
    public R<IPage<ProcessListVO>> userRequestList(@RequestBody UserRequestListQueryDTO dto, SqlQueryParams sqlQueryParams) {
        //return R.data(getProcessService().userRequestList(dto, sqlQueryParams));
        // do nothing
        return null;
    }

    @Override
    public R<?> userSubmit(@RequestBody NodesSubmitDTO nodes) {
        return getProcessService().userSubmit(nodes
                , this::getNodesService
                , this::getEdgesService
                , this::getLfHistoryService
                , this::getPresentProcessService
                , this::getTodoService) ? R.ok() : R.fail("提交失败！");
    }

    @Override
    public R<Process> detail(@PathVariable Long id) {
        return R.data(getProcessService().getById(id));
    }

}
