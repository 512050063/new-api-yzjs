package com.newapi;

import com.newapi.util.IPUtil;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

import java.net.SocketException;

@Slf4j
@SpringBootApplication
@MapperScan(basePackages= {"com.newapi.yzjs.mapper","com.newapi.payment.mapper"})
@EnableCaching
@EnableScheduling
public class NewApiApplication {

    public static void main(String[] args) throws SocketException {
        SpringApplication springApplication = new SpringApplication(NewApiApplication.class);
        springApplication.setBannerMode(Banner.Mode.OFF);
        ConfigurableApplicationContext application = springApplication.run(args);
        Environment env = application.getEnvironment();
        String port = env.getProperty("server.port");
        String path = env.getProperty("server.servlet.context-path");
        log.info("Swagger initialized successfully: {}:{}{}/doc.html", IPUtil.getHostIp(), port, path);
    }

}
