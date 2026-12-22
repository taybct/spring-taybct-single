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

package io.github.taybct.api.system.vo;

import cn.hutool.core.convert.Convert;
import io.github.taybct.api.system.domain.SysParams;
import io.github.taybct.common.enums.ParamType;
import io.github.taybct.tool.core.constant.DateConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * 系统参数扩展
 *
 * @author xijieyin <br> 2022/8/5 10:17
 * @since 1.0.0
 */
@Schema(description = "系统参数扩展")
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class SysParamsVO extends SysParams {

    @Serial
    private static final long serialVersionUID = -740944893290642789L;
    @Schema(description = "真值，带类型转换的值")
    private Object realValue;

    public Object getRealValue() {
        ParamType paramType = ParamType.valueOf(getType());
        if (paramType.equals(ParamType.DATE_TIME)) {
            return LocalDateTime.parse(getParamsVal(), DateTimeFormatter.ofPattern(DateConstants.format.YYYY_MM_DD_HH_mm_ss, Locale.CHINA));
        }
        return Convert.convert(paramType.getClazz(), getParamsVal(), null);
    }

}
