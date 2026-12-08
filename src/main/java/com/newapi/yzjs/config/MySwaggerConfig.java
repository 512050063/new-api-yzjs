package com.newapi.yzjs.config;


import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.OAuthFlow;
import io.swagger.v3.oas.models.security.OAuthFlows;
import io.swagger.v3.oas.models.security.Scopes;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;


/**
 * @author LuHengGuang
 * @since 2025-03-19 下午3:11
 * @description Swagger <a href="https://doc.xiaominfo.com">
 **/
@Configuration
public class MySwaggerConfig {

//    @Bean
//    public OpenAPI defaultOpenApi() {
//        return new OpenAPI()
//                .openapi("3.0.3")
//                .info(new Info()
//                        .title("API 接口文档")
//                        .description("企业碳资产服务平台")
//                        .termsOfService("Apache 2.0")
//                        .contact(new Contact().name("LuHengGuang"))
//                        .version("v1.0.0")
//                        .license(new License().name("Apache 2.0"))
//                )
//                .externalDocs(new ExternalDocumentation().description("内部文档"));
//    }


    @Bean
    public OpenAPI springOpenAPI() {
        OpenAPI openAPI = new OpenAPI().info(new Info().title("API 接口文档")
                .contact(new Contact().name("LuHengGuang"))
                .description("内部文档")
                .version("v1.0.0"));
        // oauth2.0 password
        openAPI.schemaRequirement(HttpHeaders.AUTHORIZATION, this.securityScheme());
        return openAPI;
    }



    private SecurityScheme securityScheme() {
        OAuthFlow clientCredential = new OAuthFlow();
        clientCredential.setTokenUrl(System.getenv().getOrDefault("SWAGGER_OAUTH_TOKEN_URL", "http://YOUR_OAUTH_HOST/ccs/sys/login/login"));
        clientCredential.setScopes(new Scopes().addString("admin", "admin123"));
        OAuthFlows oauthFlows = new OAuthFlows();
        oauthFlows.password(clientCredential);

        SecurityScheme securityScheme = new SecurityScheme();
        securityScheme.setType(SecurityScheme.Type.OAUTH2);
        securityScheme.setFlows(oauthFlows);
        return securityScheme;
    }




}