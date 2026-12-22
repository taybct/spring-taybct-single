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

package io.github.taybct.single.security.granter.demo;

import io.github.taybct.auth.security.granter.customize.CustomizeAuthenticationToken;

import java.io.Serial;

/**
 * 自定义的 demo 鉴权 token
 *
 * @author xijieyin
 */
public class DemoAuthenticationToken extends CustomizeAuthenticationToken {

    @Serial
    private static final long serialVersionUID = -8843701231315487939L;

    public DemoAuthenticationToken(CustomizeAuthenticationToken token) {
        super(token);
    }
}
