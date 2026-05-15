package com.niaka.dividend_calendar_api.common.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.Customizer.withDefaults
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.web.SecurityFilterChain

@Configuration
class SecurityConfig {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .authorizeHttpRequests { authorize ->
                authorize
                    .requestMatchers(
                        "/",
                        "/index.html",
                        "/guide.html",
                        "/faq.html",
                        "/robots.txt",
                        "/sitemap.xml",
                        "/ads.txt",
                        "/health",
                        "/debug/**",
                        "/api/debug/**",
                        "/api/stocks",
                        "/api/companies/*/dividend",
                        "/api/companies/*/quote",
                        "/api/companies/*/overview",
                        "/stock-search-debug.html",
                        "/open-dart-debug.html",
                    ).permitAll()
                    .anyRequest().authenticated()
            }
            .formLogin(withDefaults())
            .httpBasic(withDefaults())

        return http.build()
    }
}
