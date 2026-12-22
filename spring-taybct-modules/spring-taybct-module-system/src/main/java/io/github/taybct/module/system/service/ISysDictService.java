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

import io.github.taybct.api.system.domain.SysDict;
import io.github.taybct.tool.core.bean.service.IBaseService;

import java.util.List;
import java.util.Set;

/**
 * 针对表【sys_dict(字典)】的数据库操作Service
 *
 * @author 24154
 * @see SysDict
 */
public interface ISysDictService extends IBaseService<SysDict> {

    /**
     * 获取字典并存缓存
     *
     * @param dictCode 字典类型（多个）
     * @return 字典（集合）
     */
    List<SysDict> cache(String dictCode);

    /**
     * 清除缓存
     *
     * @param dictCodes 需要清除缓存的字典 code
     */
    boolean cleanCache(Set<String> dictCodes);

}
