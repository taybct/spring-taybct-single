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

package io.github.taybct.module.od.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.github.taybct.tool.core.annotation.TableFieldDefault;
import io.github.taybct.tool.core.annotation.TableFieldJSON;
import io.github.taybct.tool.core.handle.TableFieldDefaultPKHandler;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;
import java.security.Permissions;


/**
 * <pre>
 * 在线文档操作权限[t_online_doc_permit]
 * </pre>
 *
 * @author xijieyin
 * @since 2025/9/20 00:03
 */
@TableName(value = "t_online_doc_permit")
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OnlineDocPermit implements Serializable {
    @Serial
    private static final long serialVersionUID = 5822119351685997245L;
    /**
     * 主键
     */
    @TableId(value = "id")
    @JsonSerialize(using = ToStringSerializer.class)
    @TableFieldDefault(handler = TableFieldDefaultPKHandler.class)
    private Long id;

    /**
     * 文档id
     */
    @TableField(value = "doc_id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long docId;

    /**
     * 部门id
     */
    @TableField(value = "dept_id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long deptId;

    /**
     * 用户id
     */
    @TableField(value = "user_id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;

    /**
     * 文档的操作权限
     *
     * @see Permissions
     */
    @TableField(value = "permissions")
    @TableFieldJSON
    private Object permissions;

    /**
     * 是否是管理员
     */
    @TableField(value = "is_admin")
    private Byte isAdmin;

}