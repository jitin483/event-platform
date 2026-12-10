package com.addon.eventplatform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.scheduling.annotation.EnableAsync;



@SpringBootApplication
public class EventPlatformApplication
        extends SpringBootServletInitializer {

    public static void main(String[] args) {
        SpringApplication.run(EventPlatformApplication.class, args);
    }

    @Override
    protected SpringApplicationBuilder configure(
            SpringApplicationBuilder application) {
        return application.sources(EventPlatformApplication.class);
    }
}