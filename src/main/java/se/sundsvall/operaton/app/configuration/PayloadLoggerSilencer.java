package se.sundsvall.operaton.app.configuration;

import java.util.Map;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

/**
 * Turns dept44's payload logger off, since process variables carry personal data. An EnvironmentPostProcessor because
 * dept44's classpath:/config/application.properties outranks application.yml.
 */
public class PayloadLoggerSilencer implements EnvironmentPostProcessor {

	private static final String PROPERTY_SOURCE_NAME = "operatonPayloadLoggerOverride";
	private static final String LOGGER_LEVEL_KEY = "logging.level.se.sundsvall.dept44.payload";

	@Override
	public void postProcessEnvironment(final ConfigurableEnvironment environment, final @NonNull SpringApplication application) {
		environment.getPropertySources().addFirst(
			new MapPropertySource(PROPERTY_SOURCE_NAME, Map.of(LOGGER_LEVEL_KEY, "OFF")));
	}
}
