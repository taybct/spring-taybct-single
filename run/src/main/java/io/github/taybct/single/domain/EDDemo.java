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

package io.github.taybct.single.domain;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import io.github.taybct.single.handle.DeFunction;
import io.github.taybct.single.handle.EnFunction;
import io.github.taybct.tool.core.annotation.EnhanceElement;
import io.github.taybct.tool.core.annotation.EnhanceElementIgnore;
import io.github.taybct.tool.core.annotation.EnhanceElementMap;
import io.github.taybct.tool.core.annotation.EnhanceElements;
import lombok.Data;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;
import java.util.Set;

/**
 * @author XiJieYin <br> 2024/4/24 10:54
 */
@Data
@EnhanceElements(value = {"name", "address"}, parameterHandler = {
        EnFunction.class
        , EnFunction.class
}, resultHandler = {
        DeFunction.class
})
@ToString
public class EDDemo implements Serializable {

    @Serial
    private static final long serialVersionUID = 4004316763926767567L;

    private String id;

    private String name;

    @EnhanceElement(parameterHandler = {
            EnFunction.class
    }, resultHandler = {
            DeFunction.class
    })
    private String idNumber;

    @EnhanceElement(parameterHandler = {
            EnFunction.class
    })
    private String phone;

    @EnhanceElement(resultHandler = {
            DeFunction.class
    })
    private String realName;

    @EnhanceElement(parameterHandler = {
            EnFunction.class
    }, resultHandler = {
            DeFunction.class
            , DeFunction.class
    })
    private String address;

    private EDDemo children;

    @EnhanceElementIgnore
    private EDDemo childrenIgnore;

    @EnhanceElement(map = {@EnhanceElementMap("ek3")}
            , parameterHandler = {
            EnFunction.class
            , EnFunction.class
    }, resultHandler = {
            DeFunction.class
            , DeFunction.class
    })
    private Map<String, String> map;

    @EnhanceElement(map = {@EnhanceElementMap("jk2")}
            , parameterHandler = {
            EnFunction.class
            , EnFunction.class
    }, resultHandler = {
            DeFunction.class
    })
    private JSONObject jsonObject;

    @EnhanceElement(parameterHandler = {
            EnFunction.class
            , EnFunction.class
    }, resultHandler = {
            DeFunction.class
            , DeFunction.class
    })
    @EnhanceElementIgnore
    private Set<String> set;

    @EnhanceElement(parameterHandler = {
            EnFunction.class
            , EnFunction.class
    }, resultHandler = {
            DeFunction.class
            , DeFunction.class
    })
    private JSONArray jsonArray;

}
