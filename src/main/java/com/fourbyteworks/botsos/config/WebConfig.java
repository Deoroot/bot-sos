package com.fourbyteworks.botsos.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

@Configuration
public class WebConfig implements WebMvcConfigurer {

  @Value("${app.storage.base-path:./storage}") private String basePath;
  @Value("${app.storage.public-prefix:/uploads/}") private String publicPrefix;

  @Override
  public void addResourceHandlers(ResourceHandlerRegistry registry) {
    String prefix = publicPrefix.endsWith("/") ? publicPrefix : publicPrefix + "/";
    Path base = Path.of(basePath).toAbsolutePath().normalize();
    registry.addResourceHandler(prefix + "**")
            .addResourceLocations("file:" + base.toString() + "/");
  }
}