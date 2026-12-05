package com.flm.staff.configurations;

import org.jspecify.annotations.Nullable;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.flm.staff.security.JwtAuthService;

import feign.Logger;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class FeignClientConfig {

	private final JwtAuthService jwtAuthService;
	
	@Bean
	Logger.Level feignLoggerLevel() {
		return Logger.Level.FULL;
	}
	
	@Bean
	public RequestInterceptor requestInterceptor() {
		return new RequestInterceptor() {
			
			@Override
			public void apply(RequestTemplate template) {
				ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
				if(attributes != null) {
					HttpServletRequest request = attributes.getRequest();
					String authHeader = request.getHeader("Authorization");
					
					if(authHeader != null && authHeader.startsWith("Bearer ")) {
						template.header("Authorization", authHeader);
						return;
					}
				}

				// generating a new token for internal communications
				@Nullable
				Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
				
				if(authentication != null && authentication.isAuthenticated()) {
					String subject = authentication.getName();
					String role = authentication.getAuthorities().stream()
					.findFirst()
					.map(auth -> auth.getAuthority().replace("ROLE_", ""))
					.orElse("SERVICE");
					
					System.out.println("Token Subject and Role Details: "+subject+", "+role);
					String token = jwtAuthService.generateToken(subject, role);
					template.header("Authorization", "Bearer "+token);
				} else {
					// generate a service-to-service token for unauthenticated internal calls
					System.out.println("Feign: Generating service-to-service token");
					String token = jwtAuthService.generateToken("staff-service", "SERVICE");
					template.header("Authorization", "Bearer "+token);
				}
			}
		};
	}
}
