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

package io.github.taybct.module.lf.dict;

import io.github.taybct.common.dict.AbstractSysDict;
import lombok.Getter;

import java.io.Serial;

/**
 * 流程判断条件
 *
 * @author XiJieYin <br> 2023/7/13 15:56
 */
@Getter
public final class ProcessCondition extends AbstractSysDict {

    @Serial
    private static final long serialVersionUID = 6994419157274562359L;

    public ProcessCondition(String key, String val) {
        super(key, val);
    }

    /**
     * 主题（spring bean），主题订阅者计算结果，或者处理业务
     */
    public static final ProcessCondition topic = new ProcessCondition("topic", "主题（spring bean），主题订阅者计算结果，或者处理业务");
    /**
     * SpEL 表达式计算结果，或者处理业务
     */
    public static final ProcessCondition SpEL = new ProcessCondition("SpEL", "SpEL 表达式计算结果，或者处理业务");
}
