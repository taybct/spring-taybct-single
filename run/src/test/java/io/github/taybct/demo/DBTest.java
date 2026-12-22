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

//import io.github.taybct.tool.rsa.config.RSAProperties;
//import io.github.taybct.tool.rsa.util.RSACoder;

import com.alibaba.druid.filter.config.ConfigTools;
import com.baomidou.dynamic.datasource.toolkit.CryptoUtils;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @author XiJieYin <br> 2024/5/17 19:39
 */
@SpringBootTest
public class DBTest {

//    @Test
//    public void test1(){
//        String password = "password";
//        RSAProperties properties = new RSAProperties();
//        RSACoder.ini(properties);
//        String publicKey = RSACoder.getPublicKey();
//        System.out.println(publicKey);
//        String enPassword = RSACoder.encryptBase64StringByPublicKey(password);
//        System.out.println(enPassword);
//        String dePassword = RSACoder.decryptBase64StringByPrivateKey(enPassword);
//        System.out.println(dePassword);
//    }

    @SneakyThrows
    @Test
    public void test2() {
        String password = "password";
        String[] arr = ConfigTools.genKeyPair(512);
        System.out.println("privateKey:" + arr[0]);
        System.out.println("publicKey:" + arr[1]);
        System.out.println("password:" + ConfigTools.encrypt(arr[0], password));
        System.out.println("password:" + ConfigTools.encrypt(password));
    }

    @SneakyThrows
    @Test
    public void test3() {
        String password = "password";
        String encrypt = CryptoUtils.encrypt(password);
        System.out.println(encrypt);
    }
}
