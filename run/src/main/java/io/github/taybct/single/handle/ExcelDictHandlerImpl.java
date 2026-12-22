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

package io.github.taybct.single.handle;

import cn.afterturn.easypoi.handler.inter.IExcelDictHandler;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.convert.Convert;
import com.alibaba.fastjson2.JSONObject;
import io.github.taybct.api.system.domain.SysDict;
import io.github.taybct.module.system.service.ISysDictService;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * <pre>
 * EasyPOI 字典翻译
 * </pre>
 *
 * @author XiJieYin
 * @since 2024/10/11 11:25
 */
@RequiredArgsConstructor
public class ExcelDictHandlerImpl implements IExcelDictHandler {

    final ISysDictService sysDictService;

    @Override
    public List<Map> getList(String dict) {
        List<SysDict> cache = sysDictService.cache(dict);
        if (CollectionUtil.isEmpty(cache)) {
            return IExcelDictHandler.super.getList(dict);
        }
        return new ArrayList<>(cache.stream().map(JSONObject::from).toList());
    }

    @Override
    public String toName(String dict, Object obj, String name, Object value) {
        List<SysDict> cache = sysDictService.cache(dict);
        String str = Convert.toStr(value, "");
        if (CollectionUtil.isEmpty(cache)) {
            return str;
        }
        return cache.stream().filter(c -> c.getDictKey().equals(str)).map(SysDict::getDictVal).findFirst().orElse("");
    }

    @Override
    public String toValue(String dict, Object obj, String name, Object value) {
        List<SysDict> cache = sysDictService.cache(dict);
        String str = Convert.toStr(value, "");
        if (CollectionUtil.isEmpty(cache)) {
            return str;
        }
        return cache.stream().filter(c -> c.getDictVal().equals(str)).map(SysDict::getDictKey).findFirst().orElse("");
    }
}
