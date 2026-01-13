package com.repeatafterme;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class RepeatAfterMeApplication {

    public static void main(String[] args) {
        SpringApplication.run(RepeatAfterMeApplication.class, args);
    }
}
