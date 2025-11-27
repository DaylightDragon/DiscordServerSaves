package org.daylight.jda.utils.logging.slf4j;

import ch.qos.logback.classic.pattern.ClassicConverter;
import ch.qos.logback.classic.spi.ILoggingEvent;

public class ResetColorConverter extends ClassicConverter {
	@Override
	public String convert(ILoggingEvent e) {
		return Colors.RESET + "";
	}
}