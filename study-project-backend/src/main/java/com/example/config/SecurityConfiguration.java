package com.example.config;

import com.alibaba.fastjson2.JSONObject;
import com.example.entity.RestBean;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.SecurityFilterChain;

import java.io.IOException;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
                return http
                        .authorizeHttpRequests(auth -> {
                            auth.anyRequest().authenticated();
                        })
                        .formLogin(form -> {
                            form.loginProcessingUrl("/api/auth/login");
                            form.permitAll();
                            form.successHandler(this::onAuthenticationSuccess);
                            form.failureHandler(this::onAuthenticationFailure);
                        })

                        .logout(logout -> {
                            logout.logoutUrl("/api/auth/logout");
                            logout.permitAll();
                        })
                        .csrf(AbstractHttpConfigurer::disable)
                        .exceptionHandling(exception -> {
                            exception.authenticationEntryPoint(this::onAuthenticationFailure);
                        })
                        .build();
    }


    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        response.setCharacterEncoding("utf-8");
        response.getWriter().write(JSONObject.toJSONString(RestBean.success("登录成功")));
    }

    private void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException {
        response.setCharacterEncoding("utf-8");
        response.getWriter().write(JSONObject.toJSONString(RestBean.failure(401,exception.getMessage())));
    }
}
