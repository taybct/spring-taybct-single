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

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.github.taybct.api.system.domain.SysDict;
import io.github.taybct.api.system.domain.SysDictType;
import io.github.taybct.api.system.mapper.SysDictMapper;
import io.github.taybct.api.system.mapper.SysDictTypeMapper;
import io.github.taybct.module.system.service.ISysDictTypeService;
import io.github.taybct.tool.core.bean.service.BaseServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 针对表【sys_dict_type(字典类型)】的数据库操作Service实现
 *
 * @author 24154
 */
@AutoConfiguration
@Service
@RequiredArgsConstructor
public class SysDictTypeServiceImpl extends BaseServiceImpl<SysDictTypeMapper, SysDictType>
        implements ISysDictTypeService {

    final SysDictMapper sysDictMapper;

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public boolean updateById(SysDictType entity) {
        SysDictType old = getBaseMapper().selectById(entity.getId());
        // 如果是字典类型 code 发生了变化，需要同时
        if (!old.getDictCode().equals(entity.getDictCode())) {
            // 更新之前的那个 dictCode 字典的 dictCode 为现在要更新的值
            SysDict sysDict = new SysDict();
            sysDict.setDictCode(entity.getDictCode());
            sysDictMapper.update(sysDict, Wrappers.<SysDict>lambdaUpdate().eq(SysDict::getDictCode, old.getDictCode()));
        }
        return super.updateById(entity);
    }
}




