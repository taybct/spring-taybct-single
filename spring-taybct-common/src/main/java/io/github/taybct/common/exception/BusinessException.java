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

package io.github.taybct.common.exception;

import io.github.taybct.tool.core.exception.def.BaseException;
import io.github.taybct.tool.core.result.IResultCode;
import io.github.taybct.tool.core.result.ResultCode;
import org.springframework.http.HttpStatus;

/**
 * 业务异常
 *
 * @author XiJieYin <br> 2023/1/30 9:40
 */
public class BusinessException extends BaseException {

    private static final long serialVersionUID = -9167570506403463213L;

    private String code = ResultCode.BASE_ERROR.getCode();
    /**
     * http 状态码
     */
    private HttpStatus httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;

    public BusinessException(IResultCode resultCode) {
        super(resultCode);
        this.code = resultCode.getCode();
    }

    public BusinessException(IResultCode resultCode, String message) {
        super(resultCode, message);
        this.code = resultCode.getCode();
    }

    /**
     * 这里可以使用格式化输出可以看一下 <a href="https://geek-docs.com/java/java-string/java-string-format.html">java String format</a>
     *
     * @param formatMessage
     * @param args
     */
    public BusinessException(String formatMessage, Object... args) {
        super(String.format(formatMessage, args));
    }

    public BusinessException(Throwable e, String formatMessage, Object... args) {
        super(String.format(formatMessage, args), e);
    }

    /**
     * 这里可以自定义 code 应该是什么 code
     *
     * @param code code
     * @return 异常类
     */
    public BusinessException setCode(String code) {
        this.code = code;
        return this;
    }

    /**
     * 可以设置状态码
     *
     * @param httpStatus 状态码
     * @return 异常类
     * @see HttpStatus
     */
    public BusinessException setHttpStatus(HttpStatus httpStatus) {
        this.httpStatus = httpStatus;
        return this;
    }

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}
