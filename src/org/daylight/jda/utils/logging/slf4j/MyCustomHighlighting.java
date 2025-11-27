package org.daylight.jda.utils.logging.slf4j;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import ch.qos.logback.core.pattern.color.ForegroundCompositeConverterBase;

public class MyCustomHighlighting extends ForegroundCompositeConverterBase<ILoggingEvent> {

	/*@Override
	protected String transform(ILoggingEvent e, String in) {
		String logMessage = e.getFormattedMessage();
		if (shouldStay(e, in)) return logMessage;
		return null;
	}

	private boolean shouldStay(ILoggingEvent e, String in) {
		if(e.getLoggerName().equals("org.docx4j.jaxb.Context")) {
			if(e.getLevel()==Level.INFO) {
				return false;
			}
		}
		return true;
	}*/
	
	@Override
	protected String transform(ILoggingEvent e, String in) {
		return in + "\n";
	}
	
    @Override
    protected String getForegroundColorCode(ILoggingEvent event) {
        Level level = event.getLevel();
        switch (level.toInt()) {
        case Level.ERROR_INT:
            return ANSIConstants.BOLD + ANSIConstants.RED_FG;
        case Level.WARN_INT:
            return ANSIConstants.RED_FG;
        case Level.INFO_INT:
            return ANSIConstants.DEFAULT_FG;
        default:
            return ANSIConstants.DEFAULT_FG;
        }
    }
}
