package ru.kata.spring.boot_security.demo.configs;

import org.springframework.context.annotation.*;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class MvcConfig implements WebMvcConfigurer {
    @Override
    public void addViewControllers(ViewControllerRegistry r) {
        r.addRedirectViewController("/", "/admin");
        r.addViewController("/login").setViewName("login");
        r.addViewController("/access-denied").setViewName("access-denied");
        r.addViewController("/user").setViewName("user");
    }
}
