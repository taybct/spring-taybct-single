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

package io.github.taybct.demo;

import io.github.taybct.single.RunApplication;
import io.github.taybct.tool.core.constant.ISysParamsObtainService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @author XiJieYin <br> 2023/5/18 10:41
 */
@SpringBootTest(classes = RunApplication.class)
public class RedisTest {

    @Resource
    ISysParamsObtainService sysParamsObtainService;

    @Test
    public void test1() {
        String s = sysParamsObtainService.get("user_role_id");
        Object userRoleId = sysParamsObtainService.getObject("user_role_id");
        System.out.println(userRoleId);
        System.out.println(s);
    }

}
