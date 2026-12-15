package com.example.springsamples.dbbakup;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
public class Config {
  /**
   * Configure `/api/backups` endpoints publicly available.
   */
  @Bean
  @Order(0)
  public SecurityFilterChain publicFilterChain(HttpSecurity http) {
    return http.securityMatcher("/api/backups/**")
        .authorizeHttpRequests(request -> {
          request.requestMatchers("/api/backups/**").permitAll().anyRequest().denyAll();
        })
        .csrf(AbstractHttpConfigurer::disable)
        .build();
  }

  /** OpenApi documentation configuration */
  @Bean
  public OpenAPI openAPI() {
    return new OpenAPI()
        .info(
            new Info()
                .title("Spring Services DB-Backup - Sample Application")
                .description(
                    "A sample Spring Boot application demonstrating the functionalities provided by Spring Services DB-Backup"));
  }
}
