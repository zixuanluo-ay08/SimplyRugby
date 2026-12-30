package org.sqa.simplyrugby.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtInterceptor jwtInterceptor;

    public WebMvcConfig(JwtInterceptor jwtInterceptor) {
        this.jwtInterceptor = jwtInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")  // Intercept all requests
                .excludePathPatterns(    // Exclude requests that do not need to be intercepted
                        "/member/register",  // Register
                        "/member/login",     // Login
                        "/member/random",    // Random member list
                        "/member/coaches",   // List of coaches
                        "/player/random",    // Random player list
                        "/player/list",      // List of players
                        "/player/detail/**", // Details of the players
                        "/match/basic-list", // Basic match information list
                        "/match/basic-page", // Paginated basic match information
                        "/match/{id}",       // Match details
                        "/ad/list",         // Advertisement list
                        "/announcement/latest", // Latest announcements
                        "/match/list",      // Match list
                        "/team/list",       // Team list
                        "/error"           // Error
                );
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600); // Maximum validity period of pre-flight requests in seconds
    }
} 