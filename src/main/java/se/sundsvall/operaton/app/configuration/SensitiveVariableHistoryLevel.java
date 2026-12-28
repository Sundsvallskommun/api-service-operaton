package se.sundsvall.operaton.app.configuration;

import java.util.Collection;
import java.util.EnumSet;
import java.util.Set;
import org.operaton.bpm.engine.impl.history.AbstractHistoryLevel;
import org.operaton.bpm.engine.impl.history.HistoryLevel;
import org.operaton.bpm.engine.impl.history.event.HistoryEventType;
import org.operaton.bpm.engine.impl.history.event.HistoryEventTypes;
import org.operaton.bpm.engine.impl.persistence.entity.VariableInstanceEntity;

/**
 * Wraps a history level and produces no variable history for the named variables.
 *
 * <p>
 * Reports the wrapped level's id: the engine refuses to start when the id differs from the one in ACT_GE_PROPERTY.
 */
public class SensitiveVariableHistoryLevel extends AbstractHistoryLevel {

	static final String NAME = "full-without-sensitive-variables";

	private static final Set<HistoryEventTypes> VARIABLE_EVENTS = EnumSet.of(
		HistoryEventTypes.VARIABLE_INSTANCE_CREATE,
		HistoryEventTypes.VARIABLE_INSTANCE_UPDATE,
		HistoryEventTypes.VARIABLE_INSTANCE_MIGRATE,
		HistoryEventTypes.VARIABLE_INSTANCE_UPDATE_DETAIL,
		HistoryEventTypes.VARIABLE_INSTANCE_DELETE);

	private final HistoryLevel delegate;
	private final Set<String> suppressedVariables;

	public SensitiveVariableHistoryLevel(final HistoryLevel delegate, final Collection<String> suppressedVariables) {
		this.delegate = delegate;
		this.suppressedVariables = Set.copyOf(suppressedVariables);
	}

	@Override
	public int getId() {
		return delegate.getId();
	}

	@Override
	public String getName() {
		return NAME;
	}

	@Override
	public boolean isHistoryEventProduced(final HistoryEventType eventType, final Object entity) {
		if (isSuppressedVariableEvent(eventType, entity)) {
			return false;
		}
		return delegate.isHistoryEventProduced(eventType, entity);
	}

	HistoryLevel getDelegate() {
		return delegate;
	}

	Set<String> getSuppressedVariables() {
		return suppressedVariables;
	}

	private boolean isSuppressedVariableEvent(final HistoryEventType eventType, final Object entity) {
		if (!VARIABLE_EVENTS.contains(eventType)) {
			return false;
		}
		if (!(entity instanceof final VariableInstanceEntity variable)) {
			return false;
		}
		return suppressedVariables.contains(variable.getName());
	}
}
