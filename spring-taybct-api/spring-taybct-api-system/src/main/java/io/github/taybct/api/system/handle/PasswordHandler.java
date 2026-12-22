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

package io.github.taybct.api.system.handle;

import io.github.taybct.tool.core.util.sm.SM4Coder;
import lombok.SneakyThrows;

import java.nio.charset.StandardCharsets;
import java.util.function.Function;

/**
 * <pre>
 * 密码处理器
 * </pre>
 *
 * @author XiJieYin
 * @since 2024/12/20 15:15
 */
public class PasswordHandler {
    /**
     * 加密
     */
    public static class En implements Function<Object, Object> {

        @SneakyThrows
        @Override
        public Object apply(Object s) {
            return SM4Coder.getSM4().encryptBase64((String) s, StandardCharsets.UTF_8);
        }
    }

    /**
     * 解密
     */
    public static class De implements Function<Object, Object> {

        @SneakyThrows
        @Override
        public String apply(Object s) {
            return SM4Coder.getSM4().decryptStr((String) s, StandardCharsets.UTF_8);
        }
    }
}
