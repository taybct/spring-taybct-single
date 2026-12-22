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

package io.github.taybct.auth.exception;

import io.github.taybct.auth.security.util.ResponseHandler;
import io.github.taybct.tool.core.exception.handler.IGlobalExceptionReporter;
import io.github.taybct.tool.core.exception.handler.IGlobalPrinter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.RedirectUrlBuilder;
import org.springframework.security.web.util.UrlUtils;

import java.io.IOException;

/**
 * 可以返回 JSON 到前端的异常处理器
 *
 * @author xijieyin <br> 2022/12/30 15:06
 */
@Slf4j
public class JsonExceptionAuthenticationEntryPoint extends LoginUrlAuthenticationEntryPoint {

    private final IGlobalExceptionReporter globalExceptionReporter;
    private final IGlobalPrinter globalPrinter;
    private final Environment environment;

    /**
     * @param loginFormUrl            URL where the login page can be found. Should either be
     *                                relative to the web-app context path (include a leading {@code /}) or an absolute
     *                                URL.
     * @param globalExceptionReporter 异常记录
     * @param globalPrinter           异常输出
     */
    public JsonExceptionAuthenticationEntryPoint(String loginFormUrl
            , IGlobalExceptionReporter globalExceptionReporter
            , IGlobalPrinter globalPrinter, Environment environment) {
        super(loginFormUrl);
        this.globalExceptionReporter = globalExceptionReporter;
        this.globalPrinter = globalPrinter;
        this.environment = environment;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
        if (authException instanceof JsonResponseException || authException instanceof AccountStatusException) {
            new ResponseHandler(globalExceptionReporter, globalPrinter).onAuthenticationFailure(
                    request
                    , response
                    , authException
            );
        } else {
            super.commence(request, response, authException);
        }
    }

    @Override
    protected String buildRedirectUrlToLoginPage(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) {
        String loginForm = determineUrlToUseForThisRequest(request, response, authException);
        if (UrlUtils.isAbsoluteUrl(loginForm)) {
            return loginForm;
        }
        //int serverPort = getPortResolver().getServerPort(request);
        int serverPort = environment.getProperty("server.port", Integer.class, 9000);
        String scheme = request.getScheme();
        RedirectUrlBuilder urlBuilder = new RedirectUrlBuilder();
        urlBuilder.setScheme(scheme);
        urlBuilder.setServerName(request.getServerName());
        urlBuilder.setPort(serverPort);
        urlBuilder.setContextPath(request.getContextPath());
        urlBuilder.setPathInfo(loginForm);
        urlBuilder.setQuery(request.getQueryString());
        if (isForceHttps() && "http".equals(scheme)) {
            Integer httpsPort = getPortMapper().lookupHttpsPort(serverPort);
            if (httpsPort != null) {
                // Overwrite scheme and port in the redirect URL
                urlBuilder.setScheme("https");
                urlBuilder.setPort(httpsPort);
            } else {
                log.warn("Unable to redirect to HTTPS as no port mapping found for HTTP port {}", serverPort);
            }
        }
        return urlBuilder.getUrl();
    }
}
