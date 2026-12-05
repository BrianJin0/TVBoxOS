package com.github.tvbox.osc.api;

import static org.junit.Assert.assertEquals;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.nio.charset.StandardCharsets;
import java.security.Security;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/** 锁定 ApiConfig.FindResult 现有的四种配置解码行为，作为后续改动的回归基线。 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class FindResultTest {

    private static final String JSON = "{\"sites\":[{\"key\":\"a\",\"type\":3,\"api\":\"csp_A\"}]}";

    @BeforeClass
    public static void registerPkcs7Provider() {
        // 生产代码使用 Android 提供的 "PKCS7Padding"，JVM 需借 BouncyCastle 提供同名算法
        Security.addProvider(new BouncyCastleProvider());
    }

    @Test
    public void plainJsonIsReturnedUnchanged() {
        assertEquals(JSON, ApiConfig.FindResult(JSON, null));
    }

    @Test
    public void base64AfterImageMarkerIsDecoded() {
        String body = "\u0089PNG--binary--" + "abcd1234**" + Base64.getEncoder().encodeToString(JSON.getBytes(StandardCharsets.UTF_8));
        assertEquals(JSON, ApiConfig.FindResult(body, null));
    }

    @Test
    public void hexWithKeyIsDecryptedWithEcb() throws Exception {
        String key = "mykey";
        Cipher c = Cipher.getInstance("AES/ECB/PKCS5Padding");
        c.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(pad(key).getBytes(StandardCharsets.UTF_8), "AES"));
        String hex = hex(c.doFinal(JSON.getBytes(StandardCharsets.UTF_8)));
        assertEquals(JSON, ApiConfig.FindResult(hex, key));
    }

    @Test
    public void prefixed2423PayloadIsDecryptedWithCbc() throws Exception {
        String key = "abc";
        String iv = "1234567890abc"; // 13 位，与 FindResult 截取末 13 个字符一致
        Cipher c = Cipher.getInstance("AES/CBC/PKCS5Padding");
        c.init(Cipher.ENCRYPT_MODE,
                new SecretKeySpec(pad(key).getBytes(StandardCharsets.UTF_8), "AES"),
                new IvParameterSpec(pad(iv).getBytes(StandardCharsets.UTF_8)));
        String data = hex(c.doFinal(JSON.getBytes(StandardCharsets.UTF_8)));
        String payload = hex(("$#" + key + "#$").getBytes(StandardCharsets.UTF_8)) + data
                + hex(iv.getBytes(StandardCharsets.UTF_8));
        assertEquals(JSON, ApiConfig.FindResult(payload, null));
    }

    private static String pad(String s) {
        StringBuilder sb = new StringBuilder(s);
        while (sb.length() < 16) sb.append('0');
        return sb.toString();
    }

    private static String hex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
