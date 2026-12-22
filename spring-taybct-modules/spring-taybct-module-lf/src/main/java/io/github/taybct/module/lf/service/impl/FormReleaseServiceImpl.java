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
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.github.taybct.module.lf.domain.Form;
import io.github.taybct.module.lf.domain.FormRelease;
import io.github.taybct.module.lf.dto.FormReleasePublishDTO;
import io.github.taybct.module.lf.dto.FormReleaseQueryDTO;
import io.github.taybct.module.lf.mapper.FormMapper;
import io.github.taybct.module.lf.mapper.FormReleaseMapper;
import io.github.taybct.module.lf.service.IFormReleaseService;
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
 * <br>description 针对表【lf_form_release(流程表单发布表)】的数据库操作Service实现
 * @since 2023-07-21 15:18:29
 */
@AutoConfiguration
@Service
@RequiredArgsConstructor
public class FormReleaseServiceImpl extends BaseServiceImpl<FormReleaseMapper, FormRelease>
        implements IFormReleaseService {

    final FormMapper formMapper;

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public boolean publish(FormReleasePublishDTO dto) {
        if (formMapper.exists(Wrappers.<Form>lambdaQuery()
                .isNull(Form::getData)
                .eq(Form::getId, dto.getFormId()))) {
            throw new BaseException("表单设计数据为空！无法发布！");
        }
        boolean b = getBaseMapper().publish(Collections.singleton(dto)) > 0;
        if (b) {
            formMapper.update(Wrappers.<Form>lambdaUpdate()
                    .set(Form::getLastVersion, dto.getVersion())
                    .eq(Form::getId, dto.getFormId()));
        }
        return b;
    }

    @Override
    public IPage<? extends FormRelease> publishList(FormReleaseQueryDTO dto, SqlPageParams sqlPageParams) {
        sqlPageParams.allowedSort(FormRelease.class);
        return getBaseMapper().page(sqlPageParams.genPage(), dto);
    }
}




