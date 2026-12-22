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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.github.taybct.module.lf.constants.TodoListStatus;
import io.github.taybct.module.lf.domain.Todo;
import io.github.taybct.module.lf.dto.TodoListQueryDTO;
import io.github.taybct.module.lf.mapper.TodoMapper;
import io.github.taybct.module.lf.service.ITodoService;
import io.github.taybct.module.lf.vo.ProcessListVO;
import io.github.taybct.module.lf.vo.TodoListCountVO;
import io.github.taybct.module.lf.vo.UnOperator;
import io.github.taybct.tool.core.mybatis.support.SqlPageParams;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * @author admin
 * <br>description 针对表【lf_todo(待办、已办)】的数据库操作Service实现
 * @since 2023-07-17 10:05:31
 */
@AutoConfiguration
@Service
public class TodoServiceImpl extends ServiceImpl<TodoMapper, Todo>
        implements ITodoService {

    @Override
    public TodoListCountVO todoListCount(Byte status) {
        if (status == null) {
            status = TodoListStatus.TODO;
        }
        TodoListCountVO vo = new TodoListCountVO();
        vo.setTodoCount(getBaseMapper().todoCount(status, "todo_status"));
        vo.setDoneCount(getBaseMapper().todoCount(status, "done_status"));
        vo.setTypeCount(getBaseMapper().todoCount(status, "type"));
        vo.setDesignCount(getBaseMapper().todoCount(status, "design_id"));
        return vo;
    }

    @Override
    public IPage<ProcessListVO> todoList(TodoListQueryDTO dto, SqlPageParams sqlPageParams) {
        sqlPageParams.allowedSort(ProcessListVO.class);
        Page<ProcessListVO> page = sqlPageParams.genPage();
        long total = getBaseMapper().todoListCount(dto);
        List<ProcessListVO> list = Collections.emptyList();
        if (total > 0) {
            list = getBaseMapper().todoList(dto
                    , Optional.of(page.getCurrent()).map(c -> (c - 1) * page.getSize()).orElse(null)
                    , page.getSize()
                    , sqlPageParams.getPageOrder());
        }
        page.setTotal(total);
        page.setRecords(list);
        return page;
    }

    @Override
    public List<UnOperator> queryUnOperators(Set<Long> processIdSet) {
        return getBaseMapper().queryUnOperators(processIdSet);
    }

}




