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

package io.github.taybct.module.system.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.convert.Convert;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.github.taybct.api.system.domain.SysNotice;
import io.github.taybct.api.system.domain.SysNoticeUser;
import io.github.taybct.api.system.domain.SysUser;
import io.github.taybct.api.system.dto.SysNoticeUserDTO;
import io.github.taybct.api.system.feign.IWebSocketClient;
import io.github.taybct.api.system.mapper.SysNoticeMapper;
import io.github.taybct.api.system.mapper.SysUserMapper;
import io.github.taybct.api.system.vo.SysNoticeVO;
import io.github.taybct.common.constants.SysDictConstants;
import io.github.taybct.common.dict.SysDict;
import io.github.taybct.module.system.service.ISysDictService;
import io.github.taybct.module.system.service.ISysNoticeService;
import io.github.taybct.module.system.service.ISysNoticeUserService;
import io.github.taybct.tool.core.bean.ILoginUser;
import io.github.taybct.tool.core.bean.service.BaseServiceImpl;
import io.github.taybct.tool.core.mybatis.support.SqlPageParams;
import io.github.taybct.tool.core.util.MyBatisUtil;
import io.github.taybct.tool.core.websocket.enums.MessageUserType;
import io.github.taybct.tool.core.websocket.support.MessageUser;
import io.github.taybct.tool.core.websocket.support.WSR;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

/**
 * 针对表【sys_notice(消息通知)】的数据库操作Service实现
 *
 * @author xijieyin <br> 2022/10/10 15:46
 * @since 1.0.5
 */
@AutoConfiguration
@Service
@RequiredArgsConstructor
public class SysNoticeServiceImpl extends BaseServiceImpl<SysNoticeMapper, SysNotice>
        implements ISysNoticeService {

    final ISysDictService sysDictService;

    final ISysNoticeUserService sysNoticeUserService;

    final SysUserMapper sysUserMapper;

    final IWebSocketClient webSocketClient;

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public boolean clean() {
        Long userId = securityUtil.getLoginUser().getUserId();
        Set<Long> collect = sysNoticeUserService.list(Wrappers.<SysNoticeUser>lambdaQuery()
                        .eq(SysNoticeUser::getRelatedId, userId)
                        .eq(SysNoticeUser::getNoticeType, SysDict.NoticeType.USER.getKey()))
                .stream().map(SysNoticeUser::getNoticeId).collect(Collectors.toSet());
        if (CollectionUtil.isNotEmpty(collect)) {
            updateUserNotices(1, collect);
        }
        return true;
    }

    @Override
    public IPage<SysNoticeVO> userNoticesPage(Map<String, Object> sqlPageParams) {
        SqlPageParams pageParams = SqlPageParams.of(sqlPageParams).allowedSort(SysNoticeVO.class);
        IPage<SysNoticeVO> page = pageParams.genPage();
        SysNotice dto = JSONObject.parseObject(JSONObject.toJSONString(sqlPageParams), SysNotice.class);
        getNotices(dto, sqlPageParams, page.getCurrent(), page.getSize(), (total, list) -> {
            page.setTotal(total);
            page.setRecords(list);
        });
        return page;
    }

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public boolean addRelatedNotices(SysNotice notice, Collection<SysNoticeUserDTO> noticeUsers) {
        ILoginUser loginUser = securityUtil.getLoginUser();
        notice.setFromUser(loginUser.getUserId());
        SysUser sysUser = sysUserMapper.selectOne(Wrappers.<SysUser>lambdaQuery()
                .select(SysUser::getId, SysUser::getAvatar)
                .eq(SysUser::getId, notice.getFromUser()));
        notice.setFromUserName(sysUser.getNickname());
        notice.setFromUserAvatar(sysUser.getAvatar());
        if (webSocketClient != null) {
            WSR<SysNotice> message = WSR.<SysNotice>ok(notice.getMessage())
                    .setTopic(notice.getTopic())
                    .setTitle(notice.getTitle())
                    .setFromUser(new MessageUser(MessageUserType.USER, notice.getFromUser(), null))
                    .setAvatar(notice.getFromUserAvatar())
                    .setName(notice.getFromUserName())
                    .setSubType(notice.getSubType())
                    .setData(notice);
            Long[] toUserId = noticeUsers.stream()
                    .filter(nu -> nu.getNoticeType().equalsIgnoreCase(SysDict.NoticeType.USER.getKey()))
                    .map(SysNoticeUserDTO::getRelatedId).toArray(Long[]::new);
            LinkedHashSet<MessageUser> toUserSet = new LinkedHashSet<>(Arrays.stream(toUserId).map(id -> new MessageUser(MessageUserType.USER, id, null)).toList());
            message.setToUser(toUserSet);

            webSocketClient.sendMessage(JSONObject.toJSONString( message));
        }
        return !customizeSave(notice) ||
                (noticeUsers == null || noticeUsers.size() <= 0) ||
                sysNoticeUserService.saveBatch(noticeUsers.stream().map(nu -> {
                            SysNoticeUser sysNoticeUser = new SysNoticeUser(notice.getId(), nu.getRelatedId(), nu.getNoticeType(), nu.getStatus());
                            MyBatisUtil.setInsertDefaultValue(Collections.singletonList(sysNoticeUser));
                            return sysNoticeUser;
                        })
                        .collect(Collectors.toSet()));
    }

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public boolean updateUserNotices(int status, Collection<Long> noticeIds) {
        ILoginUser loginUser = securityUtil.getLoginUser();
        Set<SysNoticeUser> collect = noticeIds.stream().map(noticeId ->
                        new SysNoticeUser(noticeId, loginUser.getUserId(), SysDict.NoticeType.USER.getKey(), (byte) status))
                .collect(Collectors.toSet());
        // 把已经关联的删掉先，然后再批量保存
        collect.forEach(notice ->
                sysNoticeUserService.remove(Wrappers.<SysNoticeUser>lambdaQuery().eq(SysNoticeUser::getNoticeId, notice.getNoticeId())
                        .eq(SysNoticeUser::getRelatedId, notice.getRelatedId())
                        .eq(SysNoticeUser::getNoticeType, notice.getNoticeType())));
        return sysNoticeUserService.saveBatch(collect);
    }

    /**
     * 获取通知消息
     *
     * @param dto            {@literal 请求参数}
     * @param sqlPageParams {@literal sql 查询参数}
     * @param current        页码
     * @param size           分布大小
     * @param result         返回结果
     * @author xijieyin <br> 2022/10/10 18:23
     * @since 1.0.5
     */
    private void getNotices(SysNotice dto, Map<String, Object> sqlPageParams, Long current, Long size, BiConsumer<Long, List<SysNoticeVO>> result) {
        String pageOrder = SqlPageParams.of(sqlPageParams).allowedSort(SysNoticeVO.class).getPageOrder();
        JSONObject params = JSONObject.parseObject(JSONObject.toJSONString(dto));
        params.remove("expansion");
        List<SysNoticeVO> list = Collections.emptyList();
        Map<String, String> relatedCondition = new HashMap<>();
        sysDictService.cache(SysDictConstants.NOTICE_TYPE).stream().filter(sysDict -> sysDict.getDictVal().equalsIgnoreCase("userId"))
                .forEach(dict -> relatedCondition.put(dict.getDictKey(), Convert.toStr(securityUtil.getLoginUser().getUserId())));

        long count = baseMapper.countQuery(relatedCondition, MyBatisUtil.humpToUnderline(params));
        if (count > 0) {
            list = baseMapper.listQuery(relatedCondition
                    , MyBatisUtil.humpToUnderline(params)
                    , Optional.ofNullable(current).map(c -> (c - 1) * size).orElse(null)
                    , size
                    , pageOrder);
        }
        result.accept(count, list);

    }

}
