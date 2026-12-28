package se.sundsvall.operaton.app.configuration;

import org.operaton.bpm.engine.ProcessEngineException;
import org.operaton.bpm.engine.impl.variable.serializer.StringValueSerializer;
import org.operaton.bpm.engine.impl.variable.serializer.ValueFields;
import org.operaton.bpm.engine.variable.value.StringValue;

/**
 * The engine's string serializer with a length check. The built-in one has none, so a string longer than the
 * varchar(4000) column fails in MariaDB with a persistence error that names neither the variable nor its length.
 */
public class BoundedStringValueSerializer extends StringValueSerializer {

	static final String TOO_LONG = """
		Process variable '%s' is %d characters; the engine stores string variables in a varchar(4000) column \
		(limit configured: %d). Do not widen the column — a value this size does not belong in the engine. \
		Keep it in the service that owns it and carry a reference in the process.""";

	private final int maxLength;

	public BoundedStringValueSerializer(final int maxLength) {
		this.maxLength = maxLength;
	}

	@Override
	public void writeValue(final StringValue value, final ValueFields valueFields) {
		reject(value, valueFields);
		super.writeValue(value, valueFields);
	}

	private void reject(final StringValue value, final ValueFields valueFields) {
		final var text = value.getValue();
		if (text == null) {
			return;
		}
		if (text.length() <= maxLength) {
			return;
		}
		throw new ProcessEngineException(TOO_LONG.formatted(valueFields.getName(), text.length(), maxLength));
	}
}
