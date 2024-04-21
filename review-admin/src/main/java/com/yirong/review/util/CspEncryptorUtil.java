package com.yirong.review.util;

import com.yirong.csp.common.utils.encrypt.JasyptUtil;
import com.yirong.csp.common.utils.encrypt.SM2Util;
import com.yirong.csp.common.utils.encrypt.SM3Util;
import lombok.extern.slf4j.Slf4j;
import org.jasypt.encryption.pbe.StandardPBEStringEncryptor;
import org.jasypt.encryption.pbe.config.SimplePBEConfig;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author .Can
 * @date 2023/3/29 9:31
 * @description: CSP加解密案例
 */
@Slf4j
public class CspEncryptorUtil {

    public static final Map<String,String> enResult = new LinkedHashMap<>();
    public static final Map<String,String> deResult = new LinkedHashMap<>();

    public static void main(String[] args) {
        /** CSP各场景使用加解密情况如下：
         1. csp中yaml敏感信息加密提供两种实现方式：1、jasypt-spring-boot-starter包提供的StandardPBEStringEncryptor加密(PBE) 2、SM4加密
         2. 数据库敏感信息使用SM4加密
         3. 前端登录username、password敏感信息传参使用SM2加密 */

        //明文
        String mingwen = "root";
        //pbe密文
//        String miwen = "xuXAZrjkbVASEn6hPd8JnPxRnRErDfji";
        //sm2密文
//        String miwen = "04dd28e50995fb961918b11da2a60c4fae91a42a1c31b5c6d9dedeacc384ff963f732f5d8d0e883785d0445db6d74fc8fb8c22a7427c31c5edc7931f7cbf84f24793394f38bf4cb8a58c788cb11046cf20071061aadf8774103e7b02f3d90c62d62d153053b813bbeb3c";
        //sm4-CBC密文
//        String miwen = "ed8d3b21551e9bfe9b60b570948548f5";
        //sm4-ECB密文
        String miwen = "1c020941b735d9fb00964b62b283e48c";

        System.out.println("|-------------------------------------------Jasypt-PBE加解密------------------------------------------|");
        PBEParse(mingwen, miwen);
        System.out.println("|----------------------------------------------SM2加解密----------------------------------------------|");
        SM2Parse(mingwen, miwen);
        System.out.println("|----------------------------------------------SM3加解密----------------------------------------------|");
        //SM3明文
        SM3Parse(mingwen);
        System.out.println("|----------------------------------------------SM4加解密----------------------------------------------|");
        //SM4明文
        SM4Parse(mingwen, miwen);
        System.out.println("|—————————————————————————————————————————————最终结果-加密——————————————————————————————————————————————");
        for (Map.Entry<String, String> entry : enResult.entrySet()) {
            System.out.println("|            " + entry.getKey() + " ----------> " + entry.getValue());
        }
        System.out.println("|—————————————————————————————————————————————最终结果-解密——————————————————————————————————————————————");
        for (Map.Entry<String, String> entry : deResult.entrySet()) {
            System.out.println("|            " + entry.getKey() + " ----------> " + entry.getValue());
        }
//        System.out.println("|----------------------------------------------SM2的密钥对生成----------------------------------------------|");
//        SM2KeyPair sm2KeyPair = SM2Util.genKeyPair(false);
//        log.info("SM4公钥【{}】",sm2KeyPair.getPubKey());
//        log.info("SM4私钥【{}】",sm2KeyPair.getPriKey());
    }

    private static void SM4Parse(String sm4PlainText, String sm4CipherText) {
        //参考配置项：csp.sm.sm2PrivateKey
        String sm2PrivateKey = "442024eb61ff92a4119c53ca24b0f8d07ab738706010ee69cc70b95df6a67472";
        //参考配置项：csp.sm.sm4Key + csp.sm.sm4LaterKey (两个配置合并)
        String sm4Key = "04dc4b315ce1755b5c2dbd0011f1d59bf879e79cc7dae042587138932173ee752412333a05be1f6f48bdda1c50e17216f37e5a2f2948b0b43f462a1dc49f586c752f25d9358765a8f60c59b73e3e699926fd6bd9c224c9c420e91cba68a71dba714ac07ca7386017924c50c26e7936f2c8";
        //参考配置项：csp.sm.cbcIv
        String cbcIv = "1234567890101010";
        //参考配置项：csp.sm.sm4Mode （默认-ECB，安全新要求-CBC；如果ECB无法解密，可换成CBC尝试）
        String sm4Mode = "CBC";
        try {
            String en = JasyptUtil.sm4EncyptPwdForYmlConfig(sm2PrivateKey, sm4Key, sm4PlainText, sm4Mode, cbcIv);
            enResult.put("SM4-"+sm4Mode+"加密",en);
        } catch (Exception e) {
            e.printStackTrace();
            enResult.put("SM4-"+sm4Mode+"加密",e.getMessage());
        }

        try {
            String de = JasyptUtil.sm4decyptPwdForYmlConfig(sm2PrivateKey, sm4Key, sm4CipherText, sm4Mode, cbcIv);
            deResult.put("SM4-"+sm4Mode+"解密",de);

        } catch (Exception e) {
            e.printStackTrace();
            deResult.put("SM4解密-"+sm4Mode+"",e.getMessage());
        }


        sm4Mode = "ECB";
        try {
            String en = JasyptUtil.sm4EncyptPwdForYmlConfig(sm2PrivateKey, sm4Key, sm4PlainText, sm4Mode, cbcIv);
            enResult.put("SM4-"+sm4Mode+"加密",en);
        } catch (Exception e) {
            e.printStackTrace();
            enResult.put("SM4-"+sm4Mode+"加密",e.getMessage());
        }

        try {
            String de = JasyptUtil.sm4decyptPwdForYmlConfig(sm2PrivateKey, sm4Key, sm4CipherText, sm4Mode, cbcIv);
            deResult.put("SM4-"+sm4Mode+"解密",de);

        } catch (Exception e) {
            e.printStackTrace();
            deResult.put("SM4解密-"+sm4Mode+"",e.getMessage());
        }

        System.out.println();

    }

    private static void SM3Parse(String sm3PlainText) {
        try {
            String en = SM3Util.encrypt(sm3PlainText);
            enResult.put("SM3加密",en);
        } catch (Exception e) {
            e.printStackTrace();
            enResult.put("SM3加密",e.getMessage());
        }
        deResult.put("SM3解密","SM3无解密方法");
        System.out.println();
    }

    private static void SM2Parse(String sm2PlainText, String sm2CipherText) {
        //参考配置项：csp.sm.sm2PublicKey
        String sm2PublicK = "04EF46D28BDE3F34CCF5052191B378C0E63AAC216C59AFD6AA2BE5B8E8EBC3F9B9D88024EC1F359D7E413518ECC2E22D4DEB2DF54B9F1DCD25612CD02CD7F8DC1F";
        //参考配置项：csp.sm.sm2PrivateKey
        String sm2PrivateK = "442024eb61ff92a4119c53ca24b0f8d07ab738706010ee69cc70b95df6a67472";

        try {
            String en = SM2Util.encryptData(sm2PublicK, sm2PlainText);
            enResult.put("SM2加密",en);
        } catch (Exception e) {
            e.printStackTrace();
            enResult.put("SM2加密",e.getMessage());
        }

        try {
            String de = SM2Util.decryptData(sm2PrivateK, sm2CipherText);
            deResult.put("SM2解密",de);
        } catch (Exception e) {
            e.printStackTrace();
            deResult.put("SM2解密",e.getMessage());
        }
        System.out.println();
    }

    private static void PBEParse(String mingwen, String miwen) {
        //参考配置项：jasypt.encryptor.password
        String pwd = "csp";
        //参考配置项：jasypt.encryptor.algorithm
        String algorithm = "PBEWithMD5AndDES";
        //参考配置项：jasypt.encryptor.iv-generator-classname
        String iv = "org.jasypt.iv.NoIvGenerator";
        StandardPBEStringEncryptor encryptor = new StandardPBEStringEncryptor();
        encryptor.setConfig(getPbeConfig(pwd, algorithm, iv));
        try {
            String encrypt = encryptor.encrypt(mingwen);
            enResult.put("PBE加密",encrypt);
        } catch (Exception e) {
            e.printStackTrace();
            enResult.put("PBE加密",e.getMessage());
        }
        try {
            String decrypt = encryptor.decrypt(miwen);
            deResult.put("PBE解密",decrypt);
        } catch (Exception e) {
            e.printStackTrace();
            deResult.put("PBE解密",e.getMessage());
        }
        System.out.println();
    }

    private static SimplePBEConfig getPbeConfig(String password, String algorithm, String iv) {
        SimplePBEConfig pbeConfig = new SimplePBEConfig();
        pbeConfig.setPassword(password);
        pbeConfig.setAlgorithm(algorithm);
        pbeConfig.setIvGeneratorClassName(iv);
        return pbeConfig;
    }

}
