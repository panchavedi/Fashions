package com.Ecommerce.Trends;

import com.stripe.Stripe;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Main entry point for the DashingTrends e-commerce platform backend.
 */
@SpringBootApplication
public class TrendsApplication {

    @Value("${stripe.secret}")
    private String stripeSecret;

    public static void main(String[] args) {
        SpringApplication.run(TrendsApplication.class, args);
    }

    /**
     * Initializes the Stripe API key after the bean is constructed.
     */
    @PostConstruct
    public void initializeStripe() {
        Stripe.apiKey = this.stripeSecret;
    }

    /**
     * Configures CORS settings for cross-origin requests from the frontend.
     */
    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration corsConfig = new CorsConfiguration();
        corsConfig.setAllowedOriginPatterns(Collections.singletonList("*"));

        List<String> allowedHeaders = Arrays.asList(
                "Origin", "Content-Type", "Accept", "responseType",
                "Authorization", "x-authorization", "content-range", "range");
        corsConfig.setAllowedHeaders(allowedHeaders);

        List<String> allowedMethods = Arrays.asList(
                "GET", "POST", "PUT", "OPTIONS", "DELETE", "PATCH");
        corsConfig.setAllowedMethods(allowedMethods);

        List<String> exposedHeaders = Arrays.asList(
                "X-Total-Count", "content-range", "Content-Type",
                "Accept", "X-Requested-With", "remember-me");
        corsConfig.setExposedHeaders(exposedHeaders);

        UrlBasedCorsConfigurationSource configSource = new UrlBasedCorsConfigurationSource();
        configSource.registerCorsConfiguration("/**", corsConfig);
        return new CorsFilter(configSource);
    }
}
