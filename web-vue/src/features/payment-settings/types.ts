// Wechat Connect Setting Item
export interface WechatConnectItem {
  clientType: string;
  appId: string;
  appSecret: string;
}

// Wechat Connect Settings
export interface WechatConnectSettings {
  wechatConnectSettingItems: WechatConnectItem[];
}

// Alipay Payment Settings
export interface AlipayPaymentSettings {
  appId: string;
  privateKey: string;
  certPath: string;
  alipayPublicCertPath: string;
  rootCertPath: string;
  callbackUrl: string;
}

// Wechat Payment Settings
export interface WechatPaymentSettings {
  nativeAppId: string;
  jsapiAppId: string;
  mpAppId: string;
  h5AppId: string;
  appAppId: string;
  mchId: string;
  apiclient_key: string;
  apiclient_cert_pem: string;
  apiclient_cert_p12: string;
  serialNumber: string;
  apiKey3: string;
  platformPublicKey: string;
  callbackUrl: string;
}

// Setting entity from backend
export interface Setting {
  id: number;
  key: string;
  settingValue: string;
}

// API Response types
export interface GetSettingResponse {
  code?: number;
  success?: boolean;
  data?: Setting;
}

export interface BatchUpdateSettingRequest {
  key: string;
  settingValue: string;
}

export interface UpdateSettingResponse {
  code?: number;
  success?: boolean;
  data?: boolean;
}
