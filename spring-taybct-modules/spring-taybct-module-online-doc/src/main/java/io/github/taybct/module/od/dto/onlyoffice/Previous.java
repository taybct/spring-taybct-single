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

package io.github.taybct.module.od.dto.onlyoffice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;

/**
 * <pre>
 * 如果在保存文档后返回 changesUrl 地址，则定义上一版本文档的对象
 * </pre>
 *
 * @author XiJieYin
 * @since 2025/4/22 09:54
 */
@Data
@ToString
@Accessors(chain = true)
@AllArgsConstructor
@RequiredArgsConstructor
@Builder
@Schema(description = "如果在保存文档后返回 changesUrl 地址，则定义上一版本文档的对象")
public class Previous implements Serializable {

    @Serial
    private static final long serialVersionUID = -2202425919386168104L;

    /**
     * 定义使用 previous.url 参数指定的文档的扩展
     */
    @Schema(description = "定义使用 previous.url 参数指定的文档的扩展")
    private String fileType;
    /**
     * 定义文档先前版本的文档标识符
     */
    @Schema(description = "定义文档先前版本的文档标识符")
    private String key;
    /**
     * 定义上一版本文档的 url 地址
     */
    @Schema(description = "定义上一版本文档的 url 地址")
    private String url;

}
