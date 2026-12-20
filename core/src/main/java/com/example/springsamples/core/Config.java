package com.example.springsamples.core;

import static org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO;

import com.example.springsamples.core.oauth.OAuth2Client;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration(proxyBeanMethods = false)
@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)
public class Config {
  /** TODO: Find better alternative, For now just a workaround for exposing the public endpoint. */
  @Bean
  @Order(0)
  public SecurityFilterChain publicApiFilterChain(HttpSecurity http) {
    return http.securityMatcher("/api/db/**", "/api/public/**")
        .authorizeHttpRequests(request ->
            request
                .requestMatchers("/api/db/**", "/api/public/**")
                .permitAll()
                .anyRequest()
                .denyAll())
        .csrf(AbstractHttpConfigurer::disable)
        .build();
  }

  /** OpenAPI documentation configuration */
  @Bean
  public OpenAPI openAPI() {
    return new OpenAPI()
        .info(
            new Info()
                .title("Spring Services Core - Sample Application")
                .description(
                    "A sample Spring Boot application demonstrating the core functionalities provided by Spring Services Core"))
        .components(
            new Components()
                .addSecuritySchemes(
                    "JWT Authentication",
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .in(SecurityScheme.In.HEADER)
                        .name("Authorization"))
                .addSecuritySchemes(
                    "API Key",
                    new SecurityScheme()
                        .type(SecurityScheme.Type.APIKEY)
                        .in(SecurityScheme.In.HEADER)
                        .name("X-API-Key")));
  }

  @Bean
  public OAuth2Client authClient() {
    var restClient =
        RestClient.builder()
            .baseUrl("http://localhost:8080/realms/spring-services-samples")
            .build();
    var restClientAdapter = RestClientAdapter.create(restClient);
    var httpServiceProxyFactory = HttpServiceProxyFactory.builderFor(restClientAdapter).build();
    return httpServiceProxyFactory.createClient(OAuth2Client.class);
  }
}
