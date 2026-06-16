
package com.newapi.yzjs.config;

import lombok.Data;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;



@Data
@Component
public class Config {

    private String systemName = "YZJS API";

    @Value("${smtp.server}")
    private String server ;

    @Value("${smtp.port}")
    private Integer port ;


    @Value("${smtp.ssl-enabled}")
    private Boolean sslEnabled ;

    @Value("${smtp.provider}")
    private String provider ;

    @Value("${smtp.retries}")
    private Integer retries;

    @Value("${smtp.retry-delay-ms}")
    private Long retryDelayMs ;
    @Value("${smtp.account}")
    private String account ;
    @Value("${smtp.token}")
    private String token ;
    @Value("${smtp.from}")
    private String from ;
    @Value("${smtp.email-verification-enabled}")
    private Boolean emailVerificationEnabled;

}
