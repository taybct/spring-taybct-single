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

package io.github.taybct.api.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.github.taybct.api.system.domain.SysDept;
import io.github.taybct.api.system.dto.SysDeptQueryDTO;
import io.github.taybct.api.system.vo.DeptUserTreeVO;
import io.github.taybct.api.system.vo.SysDeptTreeVO;
import org.apache.ibatis.annotations.Param;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

/**
 * 针对表【sys_dept(部门)】的数据库操作Mapper
 *
 * @author admin
 * 2023-06-08 14:00:20
 * @see SysDept
 */
public interface SysDeptMapper extends BaseMapper<SysDept> {


    /**
     * 根据用户名称获取部门id
     *
     * @param nickname 用户名称
     * @return 部门id
     */
    List<Long> getDeptIdsByUserNickname(@Param("nickname") String nickname);

    /**
     * 用户部门树
     *
     * @param deptIdSet   需要查询的部门id集合
     * @param includeUser 是否包含搜索用户
     * @return 部门树
     */
    List<DeptUserTreeVO> deptUserTree(@Param("deptIdSet") Set<Long> deptIdSet, @Param("includeUser") boolean includeUser);

    /**
     * 查询部门树
     *
     * @param params         查询参数
     * @param operator    操作用户 id
     * @param authorities 用户权限
     * @param isRoot      是否是 ROOT 角色
     * @param deptFilter  部门过滤
     * @return 部门树
     */
    List<SysDeptTreeVO> tree(@Param("params") SysDeptQueryDTO params
            , @Param("operator") Serializable operator
            , @Param("authorities") Set<String> authorities
            , @Param("isRoot") Integer isRoot
            , @Param("deptFilter") String deptFilter);

    /**
     * 查询分页
     *
     * @param page        分页参数
     * @param params         查询参数
     * @param authorities 用户权限
     * @param isRoot      是否是 ROOT 角色
     * @param pageOrder   排序字段
     * @return 分页查询的列表
     */
    IPage<SysDept> deptFilterPage(IPage<?> page
            , @Param("pageOrder") String pageOrder
            , @Param("params") SysDeptQueryDTO params
            , @Param("operator") Serializable operator
            , @Param("authorities") Set<String> authorities
            , @Param("isRoot") Integer isRoot);

}
