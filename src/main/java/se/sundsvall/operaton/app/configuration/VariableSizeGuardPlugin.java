package se.sundsvall.operaton.app.configuration;

import java.util.ArrayList;
import java.util.List;
import org.operaton.bpm.engine.impl.cfg.AbstractProcessEnginePlugin;
import org.operaton.bpm.engine.impl.cfg.ProcessEngineConfigurationImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import static java.util.Optional.ofNullable;

/**
 * Registers BoundedStringValueSerializer as a customPre serializer, which puts it ahead of the built-in one.
 */
@Component
public class VariableSizeGuardPlugin extends AbstractProcessEnginePlugin {

	private static final Logger LOG = LoggerFactory.getLogger(VariableSizeGuardPlugin.class);

	private final int maxStringLength;

	public VariableSizeGuardPlugin(@Value("${operaton.variables.max-string-length:4000}") final int maxStringLength) {
		this.maxStringLength = maxStringLength;
	}

	@Override
	public void preInit(final ProcessEngineConfigurationImpl configuration) {
		final var serializers = new ArrayList<>(ofNullable(configuration.getCustomPreVariableSerializers()).orElseGet(List::of));
		serializers.add(new BoundedStringValueSerializer(maxStringLength));
		configuration.setCustomPreVariableSerializers(serializers);

		LOG.info("String process variables are limited to {} characters; a longer value fails naming the variable", maxStringLength);
	}
}
