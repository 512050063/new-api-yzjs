package com.newapi.payment.kit.params;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 微信支付设置
 *
 * @author Chopper
 * @since 2020-12-02 10:08
 */
@Data
@Accessors(chain = true)
public class WechatPaymentSetting {

    /**
     * JSAPI支付应用ID
     */
    private String jsapiAppId;
    /**
     * native支付应用ID
     */
    private String nativeAppId;
    /**
     * 小程序支付应用id
     */
    private String mpAppId;
    /**
     * H5支付应用ID
     */
    private String h5AppId;
    /**
     * APP支付应用ID
     */
    private String appAppId;
    /**
     * 商户号
     */
    private String mchId;
    /**
     * 私钥
     */
    private String apiclient_key;
    /**
     * pem 证书
     */
    private String apiclient_cert_pem;
    /**
     * p12 证书
     */
    private String apiclient_cert_p12;
    /**
     * 商户证书序列号
     */
    private String serialNumber;
    /**
     * apiv3私钥
     */
    private String apiKey3;
//    /**
//     * 平台证书文件路径（PEM 格式）。仅用于"平台证书"模式（响应头 Wechatpay-Serial 为证书序列号）。
//     */
//    private String platformCertPath ;
    /**
     * 平台证书序列号（与响应头 Wechatpay-Serial 对应）。留空则以证书文件中的序列号为准。
     */
    private String platformCertSerialNo;
    /**
     * 微信支付平台公钥（PEM 格式）。当响应头 Wechatpay-Serial 以 PUB_KEY_ID_ 开头时必须使用本字段。
     * 支持：-----BEGIN CERTIFICATE----- / -----BEGIN PUBLIC KEY----- 两种 PEM 内容。
     */
    private String platformPublicKey  ;
//    /**
//     * 平台公钥 ID，与响应头 Wechatpay-Serial 对应（如 PUB_KEY_ID_01111349334...）。可留空。
//     */
//    private String platformPublicKeyId;
    /**
     * 回调API地址
     */
    private String callbackUrl;
}
