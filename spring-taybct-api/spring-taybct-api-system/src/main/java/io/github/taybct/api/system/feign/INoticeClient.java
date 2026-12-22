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

package io.github.taybct.api.system.feign;

import io.github.taybct.api.system.domain.SysNotice;
import io.github.taybct.api.system.dto.SysNoticeDTO;
import io.github.taybct.api.system.feign.factory.NoticeFallbackFactory;
import io.github.taybct.common.constants.ServeConstants;
import io.github.taybct.tool.core.constant.AppConstants;
import io.github.taybct.tool.core.result.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * <pre>
 * 消息通知客户端
 * </pre>
 *
 * @author XiJieYin
 * @since 2025/8/21 18:04
 */
@FeignClient(primary = false, contextId = "noticeClient", value = ServeConstants.SERVE_ID_SYSTEM, fallbackFactory = NoticeFallbackFactory.class)
public interface INoticeClient {

    /**
     * 新增消息通知
     *
     * @param dto 通知数据传输对象
     * @return 新增结果
     */
    @PostMapping("v" + AppConstants.DEFAULT_API_VERSION + "/notice/relatedNotices")
    R<SysNotice> addRelatedNotices(@RequestBody SysNoticeDTO dto);

}
