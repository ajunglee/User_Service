package com.example.user.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

// Bean pool : bean객체들을 담아둠. 메모리 절약을 위해서

// Spring Application의 환경 설정의 일부를 담당하는 클래스
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }// Bean 등록되어있는 객체들은 다른 곳에서 자동주입 가능..service, controller..
}
