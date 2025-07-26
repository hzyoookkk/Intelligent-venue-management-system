package com.example.config;

import com.alibaba.fastjson2.JSONObject;
import com.example.entity.RestBean;
import com.example.service.AuthorizeService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.rememberme.JdbcTokenRepositoryImpl;
import org.springframework.security.web.authentication.rememberme.PersistentTokenRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.sql.DataSource;
import java.io.IOException;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfiguration {
    @Resource
    AuthorizeService authorizeService;
    @Resource
    DataSource dataSource;
    @Resource
    PasswordEncoderConfig passwordEncoderConfig;
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           PersistentTokenRepository repository) throws Exception {
                return http
                        .authorizeHttpRequests(auth -> {
                            auth.requestMatchers("/api/auth/**").permitAll();
                            auth.requestMatchers("/api/members/register").permitAll();
                            auth.requestMatchers("/api/events").permitAll();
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
                            logout.logoutSuccessHandler(this::onAuthenticationSuccess);
                        })
                        .rememberMe(remember -> {
                            remember.rememberMeParameter("remember");
                            remember.tokenRepository(repository);
                            remember.tokenValiditySeconds(3600*24*7);
                        })
                        .userDetailsService(authorizeService)
                        .csrf(AbstractHttpConfigurer::disable)
                        .exceptionHandling(exception -> {
                            exception.authenticationEntryPoint(this::onAuthenticationFailure);
                        })
                        .cors(conf -> {
                            CorsConfiguration cors = new CorsConfiguration();
                            //添加前端站点地址，这样就可以告诉浏览器信任了
                            cors.addAllowedOrigin("http://localhost:5173");//允许前端访问后端
                            cors.addAllowedOrigin("http://localhost:5174");//允许前端访问后端
                            //虽然也可以像这样允许所有 cors.addAllowedOriginPattern("*");
                            //但是这样并不安全，我们应该只许可给我们信任的站点
                            cors.setAllowCredentials(true);  //允许跨域请求中携带Cookie
                            cors.addAllowedHeader("*");   //其他的也可以配置，为了方便这里就 * 了
                            cors.addAllowedMethod("*");
                            cors.addExposedHeader("*");
                            UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                            source.registerCorsConfiguration("/**", cors);  //直接针对于所有地址生效
                            conf.configurationSource(source);
                        })
                        .build();
    }




    @Bean
    public PersistentTokenRepository persistentTokenRepository() {//持久化令牌存储
        JdbcTokenRepositoryImpl jdbcTokenRepository = new JdbcTokenRepositoryImpl();
        jdbcTokenRepository.setDataSource(dataSource);
        jdbcTokenRepository.setCreateTableOnStartup(false);
        return jdbcTokenRepository;
    }
    @Bean
    public AuthenticationManager authenticationManager() {//新版写法
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(authorizeService);
        provider.setPasswordEncoder(passwordEncoderConfig.passwordEncoder());
        return new ProviderManager(provider);
    }
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        response.setCharacterEncoding("utf-8");
        if(request.getRequestURI().endsWith("/login"))
            response.getWriter().write(JSONObject.toJSONString(RestBean.success("登录成功")));
        else if(request.getRequestURI().endsWith("/logout"))
            response.getWriter().write(JSONObject.toJSONString(RestBean.success("退出登录成功")));
    }

    private void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException {
        response.setCharacterEncoding("utf-8");
        response.getWriter().write(JSONObject.toJSONString(RestBean.failure(401,exception.getMessage())));
    }
}
