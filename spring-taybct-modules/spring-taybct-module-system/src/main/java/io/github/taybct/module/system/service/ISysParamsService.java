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

package io.github.taybct.module.system.service;

import io.github.taybct.api.system.domain.SysParams;
import io.github.taybct.tool.core.bean.service.IBaseService;

import java.util.Set;

/**
 * 针对表【sys_params(系统参数)】的数据库操作Service
 *
 * @author 24154
 * @see SysParams
 */
public interface ISysParamsService extends IBaseService<SysParams> {
    /**
     * 获取系统参数并存缓存
     *
     * @param paramsKey 系统参数键
     * @return 系统参数
     */
    String cache(String paramsKey);

    /**
     * 清除缓存
     *
     * @param paramsKeySet 需要清除缓存的字典 code
     */
    boolean cleanCache(Set<String> paramsKeySet);
}
