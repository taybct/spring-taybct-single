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
 * 验证码常量
 *
 * @author XiJieYin <br> 2023/5/23 16:20
 */
public interface CaptchaConstants {

    /**
     * 验证码键
     */
    String CAPTCHA_CODE_KEY = "captcha_code";

    /**
     * 存储在缓存里面的验证码的键 uuid
     */
    String CAPTCHA_UUID_KEY = "captcha_uuid";

    /**
     * 验证码图片
     */
    String CAPTCHA_IMG_KEY = "captcha_img";

}
