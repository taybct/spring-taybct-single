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

package io.github.taybct.common.dict;

import java.io.Serial;

/**
 * @author XiJieYin <br> 2023/5/19 17:30
 */
public abstract class AbstractSysDict implements ISysDict {
    @Serial
    private static final long serialVersionUID = -6712591123942780370L;
    private final String key;
    private final String val;

    protected AbstractSysDict(String key, String val) {
        this.key = key;
        this.val = val;
    }

    @Override
    public String getKey() {
        return key;
    }

    @Override
    public String getVal() {
        return val;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ISysDict that)) {
            return false;
        }
        return getKey().equals(that.getKey());
    }

    @Override
    public int hashCode() {
        return getKey().hashCode();
    }
}
