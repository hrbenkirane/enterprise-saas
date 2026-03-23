package com.enterprise.inventory.infrastructure.adapter.in;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.info.Contact;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.info.License;

@ApplicationPath("/")
@OpenAPIDefinition(
        info = @Info(
                title = "Enterprise Inventory Management API",
                version = "1.0.0",
                description = "REST API for managing product inventory, categories, suppliers, and reports",
                contact = @Contact(
                        name = "Enterprise Team",
                        email = "support@enterprise.com"
                ),
                license = @License(
                        name = "Apache 2.0",
                        url = "https://www.apache.org/licenses/LICENSE-2.0"
                )
        )
)
public class RestApplication extends Application {
}
