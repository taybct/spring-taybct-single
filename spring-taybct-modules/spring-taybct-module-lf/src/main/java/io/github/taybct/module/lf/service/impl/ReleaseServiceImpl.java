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

package io.github.taybct.module.lf.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.github.taybct.module.lf.domain.Design;
import io.github.taybct.module.lf.domain.Release;
import io.github.taybct.module.lf.dto.ReleasePublishDTO;
import io.github.taybct.module.lf.dto.ReleaseQueryDTO;
import io.github.taybct.module.lf.enums.DesignPermissionsType;
import io.github.taybct.module.lf.mapper.DesignMapper;
import io.github.taybct.module.lf.mapper.ReleaseMapper;
import io.github.taybct.module.lf.mapper.ReleasePermissionsMapper;
import io.github.taybct.module.lf.service.IDesignPermissionsService;
import io.github.taybct.module.lf.service.IReleaseService;
import io.github.taybct.tool.core.bean.service.BaseServiceImpl;
import io.github.taybct.tool.core.exception.def.BaseException;
import io.github.taybct.tool.core.mybatis.support.SqlPageParams;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

/**
 * @author admin
 * <br>description 针对表【lf_release(流程发布表)】的数据库操作Service实现
 * @since 2023-07-03 11:31:36
 */
@AutoConfiguration
@Service
@RequiredArgsConstructor
public class ReleaseServiceImpl extends BaseServiceImpl<ReleaseMapper, Release>
        implements IReleaseService {

    final DesignMapper designMapper;

    final IDesignPermissionsService designPermissionsService;

    final ReleasePermissionsMapper releasePermissionsMapper;

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public boolean publish(ReleasePublishDTO dto) {
        if (designMapper.exists(Wrappers.<Design>lambdaQuery()
                .isNull(Design::getData)
                .eq(Design::getId, dto.getDesignId()))) {
            throw new BaseException("流程设计数据为空！无法发布！");
        }
        if (!designPermissionsService.checkPermission(Collections.singleton(dto.getDesignId()), new DesignPermissionsType[]{
                DesignPermissionsType.PUBLISH
        })) {
            throw new BaseException("没有发布权限！");
        }
        boolean b = getBaseMapper().publish(Collections.singleton(dto)) > 0;
        if (b) {
            // 发布完，要把权限从设计图复制一份到发行
            if (!(releasePermissionsMapper.publishPermission(IdWorker.getId(), dto.getId(), dto.getDesignId()) > 0)) {
                throw new BaseException("权限保存失败！");
            }
        }
        // 更新最后版本号
        designMapper.update(Wrappers.<Design>lambdaUpdate()
                .set(Design::getLastVersion, dto.getVersion())
                .eq(Design::getId, dto.getDesignId()));
        return b;
    }

    @Override
    public IPage<? extends Release> publishList(ReleaseQueryDTO dto, SqlPageParams sqlPageParams) {
        sqlPageParams.allowedSort(Release.class);
        return getBaseMapper().page(sqlPageParams.genPage(), dto);
    }

    @Override
    public Release detail(Long id) {
        return getBaseMapper().selectByPrimaryKey(id);
    }

}




