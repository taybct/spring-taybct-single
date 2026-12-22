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
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;

/**
 * <pre>
 * 文档操作权限
 * </pre>
 *
 * @author XiJieYin
 * @since 2025/4/19 00:19
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "文档操作权限")
public class Permissions implements Serializable {

    @Serial
    private static final long serialVersionUID = 4286401453366275826L;

    /**
     * 聊天
     */
    @Schema(description = "聊天")
    private Boolean chat = true;
    /**
     * 下载
     */
    @Schema(description = "下载")
    private Boolean download = true;
    /**
     * 复制
     */
    @Schema(description = "复制")
    private Boolean copy = true;
    /**
     * 评论
     */
    @Schema(description = "评论")
    private Boolean comment = true;
    /**
     * 编辑
     */
    @Schema(description = "编辑")
    private Boolean edit = true;
    /**
     * 打印
     */
    @Schema(description = "打印")
    private Boolean print = true;

}
