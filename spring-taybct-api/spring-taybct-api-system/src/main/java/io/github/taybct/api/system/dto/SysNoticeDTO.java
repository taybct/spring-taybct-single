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

package io.github.taybct.api.system.dto;

import io.github.taybct.api.system.domain.SysNotice;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collection;

/**
 * 消息通知数据传输
 *
 * @author xijieyin <br> 2022/10/11 14:28
 * @since 1.0.5
 */
@Schema(description = "消息通知数据传输")
@Data
public class SysNoticeDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = -7597468287339560420L;

    /**
     * 通知消息主体
     */
    @NotNull(message = "[通知消息主体]不能为空")
    @Schema(description = "通知消息主体")
    private SysNotice sysNotice;
    /**
     * 消息通知附加的通知对象关系，如果不指定就是通知公告，所有人可见
     */
    @Schema(description = "消息通知附加的通知对象关系，如果不指定就是通知公告，所有人可见")
    private Collection<SysNoticeUserDTO> noticeUsers;

}
