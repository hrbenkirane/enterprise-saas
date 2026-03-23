package com.enterprise.inventory.infrastructure.config;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import jakarta.inject.Inject;
import java.util.logging.Logger;

@ApplicationScoped
public class AppConfig {

    @Inject
    @ConfigProperty(name = "app.name", defaultValue = "inventory-service")
    private String appName;

    @Inject
    @ConfigProperty(name = "app.version", defaultValue = "1.0.0")
    private String appVersion;

    @Produces
    @ApplicationScoped
    public Logger produceLogger() {
        return Logger.getLogger(appName);
    }

    public String getAppName() {
        return appName;
    }

    public String getAppVersion() {
        return appVersion;
    }
}
