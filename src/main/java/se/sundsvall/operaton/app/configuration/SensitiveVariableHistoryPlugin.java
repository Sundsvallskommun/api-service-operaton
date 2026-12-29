package se.sundsvall.operaton.app.configuration;

import java.util.List;
import org.operaton.bpm.engine.impl.cfg.AbstractProcessEnginePlugin;
import org.operaton.bpm.engine.impl.cfg.ProcessEngineConfigurationImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Wraps the engine's history level in a SensitiveVariableHistoryLevel. Runs in postInit, since with history: auto the
 * level is only resolved during init.
 */
@Component
public class SensitiveVariableHistoryPlugin extends AbstractProcessEnginePlugin {

	private static final Logger LOG = LoggerFactory.getLogger(SensitiveVariableHistoryPlugin.class);

	private final List<String> suppressedVariables;

	public SensitiveVariableHistoryPlugin(
		@Value("${operaton.history.suppressed-variables:}") final List<String> suppressedVariables) {
		this.suppressedVariables = suppressedVariables.stream().filter(name -> !name.isBlank()).toList();
	}

	@Override
	public void postInit(final ProcessEngineConfigurationImpl configuration) {
		if (suppressedVariables.isEmpty()) {
			LOG.info("No variables configured for history suppression - leaving the history level alone");
			return;
		}

		final var current = configuration.getHistoryLevel();
		if (current == null) {
			LOG.warn("No history level resolved at postInit - {} will keep being written to history", suppressedVariables);
			return;
		}
		if (current instanceof SensitiveVariableHistoryLevel) {
			LOG.info("History level already wrapped - leaving it alone");
			return;
		}

		configuration.setHistoryLevel(new SensitiveVariableHistoryLevel(current, suppressedVariables));

		LOG.info("History level '{}' (id {}) wrapped as '{}' - no history will be written for {}",
			current.getName(), current.getId(), SensitiveVariableHistoryLevel.NAME, suppressedVariables);
	}
}
