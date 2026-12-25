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

package io.github.taybct.module.system.service;



import com.baomidou.mybatisplus.core.metadata.IPage;
import io.github.taybct.api.system.domain.SysNotice;
import io.github.taybct.api.system.dto.SysNoticeFilterDTO;
import io.github.taybct.api.system.dto.SysNoticeUserDTO;
import io.github.taybct.api.system.vo.SysNoticeVO;
import io.github.taybct.tool.core.bean.service.IBaseService;
import io.github.taybct.tool.core.mybatis.support.SqlPageParams;

import java.util.Collection;

/**
 * 针对表【sys_notice(消息通知)】的数据库操作Service
 *
 * @author xijieyin <br> 2022/10/10 15:46
 * @since 1.0.5
 */
public interface ISysNoticeService extends IBaseService<SysNotice> {

    /**
     * 消除消息通知（全部改为已读）
     *
     * @return 是否清除成功
     */
    boolean clean();

    /**
     * 用户消息分页
     *
     * @param dto 查询条件
     * @param pageParams sql 查询参数
     * @return {@code IPage<SysNoticeVO>}
     * @author xijieyin <br> 2022/10/10 16:49
     * @since 1.0.5
     */
    IPage<SysNoticeVO> userNoticesPage(SysNoticeFilterDTO dto, SqlPageParams pageParams);

    /**
     * 添加消息通知
     *
     * @param notice      消息通知
     * @param noticeUsers 消息通知附加的通知对象关系，如果不指定就是通知公告，所有人可见
     * @return boolean
     * @author xijieyin <br> 2022/10/11 14:03
     * @since 1.0.5
     */
    boolean addRelatedNotices(SysNotice notice, Collection<SysNoticeUserDTO> noticeUsers);

    /**
     * 批量更新用户消息
     *
     * @param status    [状态(0不可见 1 已读 2待办)]不能为空
     * @param noticeIds 消息 id
     * @return boolean
     * @author xijieyin <br> 2022/10/11 10:32
     * @since 1.0.5
     */
    boolean updateUserNotices(int status, Collection<Long> noticeIds);

}
