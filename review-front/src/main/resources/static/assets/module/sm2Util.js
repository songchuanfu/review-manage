layui.define(['jquery', 'admin', 'config', 'sm'], function (exports) {
    var $ = layui.jquery;
    var layer = layui.layer;
    var config = layui.config;
    var admin = layui.admin;
    var SM = layui.sm;

    let obj = {
        //获取国密2私钥
        getSm2PrivateKey: function () {
            return new Promise((resolve, reject) => {
                let privateKey = config.getPrivateKey();

                if (privateKey) {
                    //成功回调
                    resolve(privateKey);
                    return;
                }

                let uri;
                if (config.isEnableBlur) {
                    uri = "users/getSm2PrivateKey?isBlur=true";
                } else {
                    uri = "users/getSm2PrivateKey";
                }

                admin.req(uri, {}, function (res) {
                    if (0 == res.code) {
                        if (config.isEnableBlur) {
                            privateKey = config.processKey(config.priKey) + config.processKey(res.data);
                        } else {
                            privateKey = config.priKey + res.data;
                        }

                        //放到存储
                        config.putPrivateKey(privateKey);

                        //成功回调
                        resolve(privateKey);
                    } else {
                        admin.error('获取解密信息出错');
                    }
                });
            });
        },
        //sm2加密
        sm2Encrypt: function (val) {
            if (val) {
                return SM.SG_sm2Encrypt(val, config.getPublicKey());
            } else {
                return '';
            }
        },
        //sm2解密，默认从存储中获取
        sm2Decrypt: function (val, key = config.getPrivateKey()) {
            if (val) {
                return SM.SG_sm2Decrypt(val, key);
            } else {
                return '';
            }
        }
    };


    exports("sm2Util", obj);
});
