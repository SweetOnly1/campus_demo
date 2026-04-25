package com.campus.share.config;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    @Value("${app.file-storage.local-dir:uploads/items}")
    private String localDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        List<String> locations = resolveCandidateLocations(localDir);
        registry.addResourceHandler("/uploads/items/**")
                .addResourceLocations(locations.toArray(String[]::new));
    }

    private List<String> resolveCandidateLocations(String configuredPath) {
        Path configured = Paths.get(configuredPath);
        Set<String> candidates = new LinkedHashSet<>();

        // Primary location from configured value.
        candidates.add(configured.toAbsolutePath().normalize().toUri().toString());

        // Compatibility location for running backend from ./backend while files are in project-root uploads.
        if (!configured.isAbsolute()) {
            Path parent = Paths.get("").toAbsolutePath().normalize().resolve("..").resolve(configured).normalize();
            candidates.add(parent.toUri().toString());
        }

        return new ArrayList<>(candidates);
    }
}
