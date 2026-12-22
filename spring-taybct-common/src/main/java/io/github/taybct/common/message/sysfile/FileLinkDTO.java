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

package io.github.taybct.common.message.sysfile;

import lombok.*;

import java.io.Serial;
import java.io.Serializable;

/**
 * 文件关联
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class FileLinkDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 文件名（路径）
     */
    private String path;
    /**
     * 是否在使用中
     */
    private Integer linked;
    /**
     * 关联的表
     */
    private String linkedTable;
    /**
     * 关联的表的 id
     */
    private Long linkedTableId;
    /**
     * 是否已删除
     */
    private Integer isDeleted;
    /**
     * 文件管理服务器类型（local,oss,fdfs,minio）
     */
    private String manageType;
    /**
     * 文件类型
     */
    private String fileType;
    /**
     * 更新人
     */
    private Long updateUser;

}