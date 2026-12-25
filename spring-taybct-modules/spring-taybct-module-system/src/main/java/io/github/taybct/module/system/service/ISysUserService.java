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
import io.github.taybct.api.system.domain.SysUser;
import io.github.taybct.api.system.dto.OAuth2UserDTO;
import io.github.taybct.api.system.dto.SysUserQueryDTO;
import io.github.taybct.api.system.dto.UserPassCheckDTO;
import io.github.taybct.api.system.dto.WechatUserCreateDTO;
import io.github.taybct.api.system.vo.UserInfoVO;
import io.github.taybct.tool.core.bean.service.IBaseService;
import io.github.taybct.tool.core.mybatis.support.SqlPageParams;

import java.util.List;

/**
 * @author xijieyin
 */
public interface ISysUserService extends IBaseService<SysUser> {

    IPage<SysUser> queryPage(SysUserQueryDTO dto, SqlPageParams pageParams);

    List<SysUser> queryList(SysUserQueryDTO dto, SqlPageParams pageParams);

    /**
     * 检查用户是否已经存在
     *
     * @param dto 需要校验的用户信息
     */
    boolean userPassableCheck(UserPassCheckDTO dto);

    /**
     * 个人中心修改信息
     *
     * @param domain 用户信息
     * @return 是否修改成功
     */
    boolean updateMyInfo(SysUser domain);

    /**
     * 根据字段获取用户信息
     *
     * @param field 字段名
     * @param value 值
     * @return OAuth2UserDTO
     */
    OAuth2UserDTO getUserByFiled(String field, String value);

    /**
     * 根据用户 id 获取用户信息，可以获取所有关于这个用户的信息
     *
     * @param userId 用户 id
     * @return UserInfoVO
     */
    UserInfoVO getUserInfoByUserId(Long userId);

    /**
     * 修改用户密码
     *
     * @param old 旧密码
     * @param now 新密码
     * @return boolean
     */
    boolean modifyPasswd(String old, String now);

    /**
     * 重置用户密码
     *
     * @param userId 用户 id
     * @return boolean
     */
    boolean resetPasswd(Long... userId);

    /**
     * 重置用户密码
     *
     * @param password 密码
     * @param userId   用户 id
     * @return boolean
     * @author xijieyin <br> 2022/9/16 17:40
     * @since 1.0.3
     */
    boolean resetPasswd(String password, Long... userId);

    /**
     * 创建微信用户并返回登录用户信息
     *
     * @param dto 微信用户信息
     * @return OAuth2UserDTO
     */
    OAuth2UserDTO addWechatUser(WechatUserCreateDTO dto);

}
