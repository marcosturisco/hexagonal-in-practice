package com.turisco.learning.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Users allowed to call the API, read from application.yml (app.security.users).
 */
@ConfigurationProperties(prefix = "app.security")
public record SecurityProperties(List<User> users) {

    public record User(String username, String password, List<String> roles) {
    }
}
