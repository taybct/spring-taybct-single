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

package io.github.taybct.module.od.constant;


/**
 * <pre>
 * 文档字段类型
 * </pre>
 *
 * @author xijieyin
 * @since 2025/9/20 00:02
 */
public interface DocFieldType {
    /**
     * 其他
     */
    String OTHER = "0";
    /**
     * 字符串
     */
    String STRING = "1";
    /**
     * 数字
     */
    String NUMBER = "2";
    /**
     * 日期
     */
    String DATE = "3";
    /**
     * 字典
     */
    String DICT = "4";
    /**
     * 布尔
     */
    String BOOLEAN = "5";
    /**
     * JSON
     */
    String JSON = "6";
}
