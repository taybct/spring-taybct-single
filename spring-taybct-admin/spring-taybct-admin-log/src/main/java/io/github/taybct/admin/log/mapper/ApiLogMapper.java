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

package io.github.taybct.admin.log.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.taybct.admin.log.domain.ApiLog;

/**
 * 日志管理 Mapper 接口
 *
 * @author xijieyin <br> 2022/8/4 19:09
 * @since 1.0.0
 */
public interface ApiLogMapper extends BaseMapper<ApiLog> {
    /**
     * 因为 mybatis plus 有配置租户条件，然后如果要记录登录日志，这里插入日志的时候就不能判断当然登录用户是否有租户信息
     * 所以要重写一下 mybatis plus 的默认插入方法
     *
     * @param entity 日志实体类
     * @return int
     * @author xijieyin <br> 2022/8/4 19:09
     * @since 1.0.0
     */
    @Override
    @InterceptorIgnore(tenantLine = "true")
    int insert(ApiLog entity);

}




