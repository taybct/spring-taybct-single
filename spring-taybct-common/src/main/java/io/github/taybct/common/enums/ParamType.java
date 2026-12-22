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

package io.github.taybct.common.enums;

import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 系统参数类型
 *
 * @author xijieyin <br> 2022/12/6 14:56
 * @since 2.0.2
 */
@Getter
public enum ParamType {
    /**
     * 字符串
     */
    STRING("STRING", String.class),
    /**
     * 数字
     */
    NUMBER("NUMBER", Double.class),
    /**
     * 布尔
     */
    BOOLEAN("BOOLEAN", Boolean.class),
    /**
     * 日期
     */
    DATE_TIME("DATE_TIME", LocalDateTime.class);
    private final String name;
    private final Class<?> clazz;

    ParamType(String name, Class<?> clazz) {
        this.name = name;
        this.clazz = clazz;
    }
}