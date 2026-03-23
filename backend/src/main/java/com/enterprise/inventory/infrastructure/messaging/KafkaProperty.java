package com.enterprise.inventory.infrastructure.messaging;

import jakarta.inject.Qualifier;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.*;

/**
 * CDI qualifier used to disambiguate Kafka configuration values produced by
 * {@link KafkaConfig}.
 * <p>
 * Usage example:
 * <pre>
 *     &#64;Inject
 *     &#64;KafkaProperty("bootstrapServers")
 *     String bootstrapServers;
 * </pre>
 * </p>
 */
@Qualifier
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({FIELD, METHOD, PARAMETER, TYPE})
public @interface KafkaProperty {

    /**
     * A logical name identifying the Kafka configuration property.
     *
     * @return the property name
     */
    String value();
}
