package com.techlab.config;

import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

  private final String[] origenesPermitidos;

  public CorsConfig(@Value("${app.cors.allowed-origins:*}") String origenes) {
    String[] calculados = Arrays.stream(origenes.split(","))
        .map(String::trim)
        .filter(texto -> !texto.isEmpty())
        .toArray(String[]::new);
    origenesPermitidos = calculados.length == 0 ? new String[]{"*"} : calculados;
  }

  @Override
  public void addCorsMappings(CorsRegistry registry) {
    registry.addMapping("/**")
        .allowedOrigins(origenesPermitidos)
        .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
        .allowedHeaders("*");
  }
}
