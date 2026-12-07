package com.petmily.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import com.petmily.service.UploadStorage;

@Configuration
public class Web implements WebMvcConfigurer {
	private final AdminAuthorizationInterceptor adminAuthorizationInterceptor;

	public Web(AdminAuthorizationInterceptor adminAuthorizationInterceptor) {
		this.adminAuthorizationInterceptor = adminAuthorizationInterceptor;
	}

	@Override
	public void addInterceptors(org.springframework.web.servlet.config.annotation.InterceptorRegistry registry) {
		registry.addInterceptor(adminAuthorizationInterceptor);
	}

	@Override
	public void addViewControllers(ViewControllerRegistry registry) {
		registry.addRedirectViewController("/", "/api/home");

	}

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry.addMapping("/**")
				.allowedOrigins("https://petmilyreal.netlify.app", "https://175.45.192.191")
				.allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
				.allowCredentials(true)
				.allowedHeaders("*");
	}

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		String uploadLocation = UploadStorage.directory().toUri().toString();
		if (!uploadLocation.endsWith("/")) uploadLocation += "/";
		registry.addResourceHandler("/uploadImages/**").addResourceLocations(uploadLocation);
	}
}
