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

import org.springframework.security.authentication.AccountStatusException;

import java.io.Serial;

/**
 * 用户异常
 *
 * @author xijieyin <br> 2022/12/30 14:08
 */
public class AccountException extends AccountStatusException implements JsonResponseException {

    @Serial
    private static final long serialVersionUID = 1717972004481857851L;

    public AccountException(String msg) {
        super(msg);
    }

    public AccountException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
