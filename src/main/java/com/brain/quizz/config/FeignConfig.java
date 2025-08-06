package com.brain.quizz.config;

import feign.Request;
import feign.Retryer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignConfig {

    @Bean
    public Request.Options options() {
        return new Request.Options(5000, 10000); // connectTimeout, readTimeout
    }

    @Bean
    public Retryer retryer() {
        return new Retryer.Default(100, 1000, 3); // period, maxPeriod, maxAttempts
    }
}
