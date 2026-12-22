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

package io.github.taybct.common.constants;

/**
 * 验证码类型
 *
 * @author xijieyin <br> 2022/12/7 15:24
 * @since 2.0.2
 */
public interface CaptchaType {
    /**
     * 圆圈干扰验证码
     */
    String CIRCLE = "CIRCLE";
    /**
     * gif 动图验证码类
     */
    String GIF = "GIF";
    /**
     * 使用干扰线方式生成的图形验证码
     */
    String LINE = "LINE";
    /**
     * 扭曲干扰验证码
     */
    String SHEAR = "SHEAR";
}