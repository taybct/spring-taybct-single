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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import io.github.taybct.module.lf.domain.Todo;
import io.github.taybct.module.lf.dto.TodoListQueryDTO;
import io.github.taybct.module.lf.vo.ProcessListVO;
import io.github.taybct.module.lf.vo.TodoListCountVO;
import io.github.taybct.module.lf.vo.UnOperator;
import io.github.taybct.tool.core.mybatis.support.SqlPageParams;

import java.util.List;
import java.util.Set;

/**
 * @author admin
 * <br>description 针对表【lf_todo(待办、已办)】的数据库操作Service
 * @since 2023-07-17 10:05:31
 */
public interface ITodoService extends IService<Todo> {
    /**
     * 待办数量查询
     *
     * @param status 状态
     * @return 数量
     */
    TodoListCountVO todoListCount(Byte status);

    /**
     * 待办、已办列表
     *
     * @param dto            查询参数
     * @param sqlPageParams 分布查询参数
     * @return 分页
     */
    IPage<ProcessListVO> todoList(TodoListQueryDTO dto, SqlPageParams sqlPageParams);

    /**
     * 查询流程未操作者
     *
     * @param processIdSet 流程 id
     * @return 未操作者集合
     */
    List<UnOperator> queryUnOperators(Set<Long> processIdSet);

}
