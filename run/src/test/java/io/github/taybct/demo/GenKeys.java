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

import cn.hutool.crypto.digest.SM3;
import cn.hutool.crypto.symmetric.SymmetricCrypto;
import io.github.taybct.tool.core.util.rsa.RSACoder;
import io.github.taybct.tool.core.util.sm.SM2Coder;
import io.github.taybct.tool.core.util.sm.SM3Coder;
import io.github.taybct.tool.core.util.sm.SM4Coder;
import lombok.SneakyThrows;
import org.bouncycastle.asn1.x500.X500Name;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * <pre>
 *
 * </pre>
 *
 * @author XiJieYin
 * @since 2024/8/31 02:07
 */
public class GenKeys {

    @SneakyThrows
    @Test
    public void jwtKey() {
        X500Name build = RSACoder.createStdBuilder().build();
        RSACoder.genRSACACert("jwt", "taybct", build, build, 7776000, certificateBuilder -> {
        }, new String[]{RSACoder.CER_PATH + RSACoder.PRIVATE_KEY_NAME.replace("rsa", "jwt")
                , RSACoder.CER_PATH + RSACoder.CER_NAME.replace("rsa", "jwt")
                , RSACoder.CER_PATH + RSACoder.KEY_STORE_NAME.replace("rsa", "jwt")});
    }

    @SneakyThrows
    @Test
    public void rsaKey() {
        RSACoder.genRSACACert("rsa", "taybct", 7776000, certificateBuilder -> {
        });
    }

    @SneakyThrows
    @Test
    public void rsaKeyLimited() {
        X500Name build = RSACoder.createStdBuilder().build();
        RSACoder.genRSACACert("limited", "taybct", build, build, 7776000, certificateBuilder -> {
        }, new String[]{RSACoder.CER_PATH + RSACoder.PRIVATE_KEY_NAME.replace("rsa", "limited")
                , RSACoder.CER_PATH + RSACoder.CER_NAME.replace("rsa", "limited")
                , RSACoder.CER_PATH + RSACoder.KEY_STORE_NAME.replace("rsa", "limited")});
    }

    @SneakyThrows
    @Test
    public void sm2Key() {
        SM2Coder.genSM2CACert("sm2", "taybct", 7776000, certificateBuilder -> {
        });
    }

    @SneakyThrows
    @Test
    public void sm3Key() {
        SM3Coder.genSM3SecretKey();
    }

    @SneakyThrows
    @Test
    public void sm4Key() {
        SM4Coder.genSM4SecretKey();
    }

    @Test
    public void all() {
        jwtKey();
        rsaKey();
        rsaKeyLimited();
        sm2Key();
        sm3Key();
        sm4Key();
    }

    /**
     * 轮换项目专属证书/密钥（由 taybct.py init / keys rotate 调用）。
     * <p>
     * 环境变量：
     * TAYBCT_KEY_DIR - 输出目录（必填，通常是 *-common 或 run 的 src/main/resources）
     * TAYBCT_KEY_VALIDITY_DAYS - 证书有效期天数（默认 3650）
     * TAYBCT_DEFAULT_PASSWORD - 重置后的默认用户密码明文（默认 123456）
     * TAYBCT_RESULT_FILE - 可选，结果文件（首行 password=SM4(SM3(明文))）
     */
    @SneakyThrows
    @Test
    public void rotate() {
        String dir = System.getenv("TAYBCT_KEY_DIR");
        if (dir == null || dir.isBlank()) {
            throw new IllegalStateException("TAYBCT_KEY_DIR 未设置");
        }
        Files.createDirectories(Paths.get(dir));
        String base = dir.replace('\\', '/');
        if (!base.endsWith("/")) {
            base = base + "/";
        }
        long validityDays = Long.parseLong(System.getenv().getOrDefault("TAYBCT_KEY_VALIDITY_DAYS", "3650"));
        long expiresIn = validityDays * 24L * 3600L;
        String plain = System.getenv().getOrDefault("TAYBCT_DEFAULT_PASSWORD", "123456");

        X500Name rsaName = RSACoder.createStdBuilder().build();
        genRsaCert("jwt", "jwt", rsaName, expiresIn, base);
        genRsaCert("rsa", "rsa", rsaName, expiresIn, base);
        X500Name sm2Name = SM2Coder.createStdBuilder().build();
        genSM2Cert("sm2", sm2Name, expiresIn, base);
        SM3Coder.genSM3SecretKey(base + "sm3.key");
        SM4Coder.genSM4SecretKey(base + "sm4.key");

        byte[] sm3Key = Files.readAllBytes(Paths.get(base + "sm3.key"));
        byte[] sm4Key = Files.readAllBytes(Paths.get(base + "sm4.key"));
        String digest = new SM3(sm3Key).digestHex(plain, StandardCharsets.UTF_8);
        String encoded = new SymmetricCrypto("SM4/ECB/PKCS5Padding", sm4Key)
                .encryptBase64(digest, StandardCharsets.UTF_8);

        String resultFile = System.getenv("TAYBCT_RESULT_FILE");
        if (resultFile != null && !resultFile.isBlank()) {
            String content = "password=" + encoded + "\n"
                    + "default-password=" + plain + "\n"
                    + "validity-days=" + validityDays + "\n";
            Files.writeString(Paths.get(resultFile), content, StandardCharsets.UTF_8);
        }
        System.out.println("TAYBCT_KEY_ROTATE_OK");
    }

    @SneakyThrows
    private static void genRsaCert(String alias, String name, X500Name name500, long expiresIn, String base) {
        String key = base + name + ".key";
        String cer = base + name + ".cer";
        String jks = base + name + ".jks";
        RSACoder.genRSACACert(alias, "taybct", name500, name500, expiresIn,
                certificateBuilder -> {
                }, new String[]{key, cer, jks});
        Files.deleteIfExists(Paths.get(key));
        Files.deleteIfExists(Paths.get(cer));
    }

    @SneakyThrows
    private static void genSM2Cert(String alias, X500Name name500, long expiresIn, String base) {
        String key = base + alias + ".key";
        String cer = base + alias + ".cer";
        String jks = base + alias + ".jks";
        SM2Coder.genSM2CACert(alias, "taybct", name500, name500, expiresIn,
                certificateBuilder -> {
                }, new String[]{key, cer, jks});
        Files.deleteIfExists(Paths.get(key));
        Files.deleteIfExists(Paths.get(cer));
    }
}
