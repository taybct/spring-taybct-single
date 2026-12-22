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

package io.github.taybct.api.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.taybct.api.system.domain.SysNotice;
import io.github.taybct.api.system.vo.SysNoticeVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 针对表【sys_notice(消息通知)】的数据库操作Mapper
 *
 * @author xijieyin <br> 2022/10/10 15:57
 * @see SysNotice
 * @since 1.0.5
 */
public interface SysNoticeMapper extends BaseMapper<SysNotice> {

    /**
     * 统计查询
     *
     * @param relatedCondition 关联条件
     * @param params           查询参数
     * @return long
     */
    long countQuery(@Param("relatedCondition") Map<String, String> relatedCondition, @Param("params") Map<String, Object> params);

    /**
     * 条件查询
     *
     * @param relatedCondition 关联关系查询条件
     * @param params           查询参数
     * @param offset           查询起始位置
     * @param size             大小
     * @param pageOrder        排序字段
     * @return {@code List<SysNoticeVO>}
     * @author xijieyin <br> 2022/10/10 15:57
     * @since 1.0.5
     */
    List<SysNoticeVO> listQuery(@Param("relatedCondition") Map<String, String> relatedCondition
            , @Param("params") Map<String, Object> params
            , @Param("offset") Long offset
            , @Param("size") Long size
            , @Param("pageOrder") String pageOrder);

}




