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

package io.github.taybct.single.service;

import io.github.taybct.single.domain.EDDemo;

import java.util.List;
import java.util.Map;

/**
 * @author XiJieYin <br> 2024/4/24 10:54
 */
public interface IEDDemoService {

    EDDemo add(EDDemo demo);

    List<EDDemo> addBatch(List<EDDemo> list);

    List<String> edStr(String str1, String str2, String str3);

    Map<String, String> edMap(String str1
            , String str2, List<String> strCollection, Map<String, String> map, EDDemo edDemo);

    Map<String, String> edMapStr(Map<String, String> map);
}
