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

package io.github.taybct.auth.exception;

import org.springframework.security.core.AuthenticationException;

import java.io.Serial;

/**
 * 鉴权服务器异常，这个一般是发生在鉴权的时候，其他时候都应该有对应的异常处理器去处理异常
 *
 * @author xijieyin <br> 2022/12/30 15:24
 */
public class AuthenticationServerException extends AuthenticationException implements JsonResponseException {
    @Serial
    private static final long serialVersionUID = 4015485126564312480L;

    public AuthenticationServerException(String msg) {
        super(msg);
    }

    public AuthenticationServerException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
