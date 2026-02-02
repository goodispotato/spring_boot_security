package com.cos.security1.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true) // 메서드 기준으로 권한 설정
public class SecurityConfig {

    @Bean
    public BCryptPasswordEncoder encodePwd() { // 비밀번호 암호화 도구
        return new BCryptPasswordEncoder();
    }

    @Bean
    protected SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                .requestMatchers("/user").authenticated()
                .requestMatchers("/manager")
                        .hasAnyRole("ADMIN", "MANAGER")
                .requestMatchers("/admin")
                        .hasRole("ADMIN")
                .anyRequest().permitAll() // 위 주소들만 아니면 누구나 어디든 들어갈 수 있음
                )
                .formLogin(form -> form
                        .loginPage("/loginForm")
                        .permitAll()
                        .loginProcessingUrl("/login") // 시큐리티가 대신 로그인 기능을 수행하므로, 컨트롤러에 로그인 기능을 따로 구현하지 않아도 됨
                        .defaultSuccessUrl("/") // 로그인 성공하면 메인 페이지로 이동
                );

        return http.build();
    }
}
