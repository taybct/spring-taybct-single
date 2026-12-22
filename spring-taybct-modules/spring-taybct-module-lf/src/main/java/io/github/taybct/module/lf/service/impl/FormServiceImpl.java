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

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.github.taybct.module.lf.domain.Form;
import io.github.taybct.module.lf.mapper.FormMapper;
import io.github.taybct.module.lf.service.IFormService;
import io.github.taybct.tool.core.bean.service.BaseServiceImpl;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author admin
 * <br>description 针对表【lf_form(流程表单)】的数据库操作Service实现
 * @since 2023-07-21 15:18:29
 */
@AutoConfiguration
@Service
public class FormServiceImpl extends BaseServiceImpl<FormMapper, Form>
        implements IFormService {

    @Setter
    @Getter
    protected String field = "id,create_user,create_time,update_user,update_time,is_deleted,name,status,description,type,path,last_version";

    @Override
    public <E extends IPage<Form>> E page(E page, Wrapper<Form> queryWrapper) {
        ((QueryWrapper<Form>) queryWrapper).select(field.split(","));
        return super.page(page, queryWrapper);
    }

    @Override
    public List<Form> list(Wrapper<Form> queryWrapper) {
        ((QueryWrapper<Form>) queryWrapper).select(field.split(","));
        return super.list(queryWrapper);
    }

}




