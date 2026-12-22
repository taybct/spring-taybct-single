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

package io.github.taybct.module.od.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import io.github.taybct.module.od.domain.OnlineDoc;
import io.github.taybct.module.od.domain.OnlineDocPermit;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serial;
import java.util.Set;

/**
 * <pre>
 * 在线文档返回结果 vo
 * </pre>
 *
 * @author xijieyin
 * @since 2025/9/20 03:15
 */
@EqualsAndHashCode(callSuper = true)
@Schema(description = "在线文档返回结果 vo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class OnlineDocVO extends OnlineDoc {
    @Serial
    private static final long serialVersionUID = -30862213294989411L;

    /**
     * 是否是管理员
     */
    @TableField(value = "admin")
    private Byte isAdmin;

    /**
     * 文档共享范围
     */
    @Schema(description = "文档共享范围")
    private Set<OnlineDocPermit> onlineDocPermitSet;

}
