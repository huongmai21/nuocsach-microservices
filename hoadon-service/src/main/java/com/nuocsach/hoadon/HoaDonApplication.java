package com.nuocsach.hoadon;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class HoaDonApplication {
    public static void main(String[] args) {
        SpringApplication.run(HoaDonApplication.class, args);
    }

    /** RestTemplate dùng cho inter-service call sang canho-service */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
