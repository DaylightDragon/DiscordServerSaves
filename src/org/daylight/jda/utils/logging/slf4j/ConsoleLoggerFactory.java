package org.daylight.jda.utils.logging.slf4j;

import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.StackWalker;
import java.lang.StackWalker.StackFrame;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConsoleLoggerFactory {
	private static final Logger STDOUT_LOGGER = LoggerFactory.getLogger("STDOUTLogger");
	private static final Logger SYSERR_LOGGER = LoggerFactory.getLogger("SystemErrorsLogger");
	private static final boolean printStdoutSource = true;
	private static final boolean printStdoutSourceWithWalker = true;
	private static final boolean printLineNumber = true;
	private static boolean initialized = false;
	
	public static void init() {
		if(initialized) return;
		System.setOut(new StdoutPrintStream(System.out));
        System.setErr(new ErrPrintStream(System.err));
        initialized = true;
	}
	
    public static Logger getLogger(Class<?> clazz) {
    	init();
        Logger logger = LoggerFactory.getLogger(clazz);
        return logger;
    }
    
    public static Logger getLogger(String name) {
    	init();
        Logger logger = LoggerFactory.getLogger(name);
        return logger;
    }
    
    private static class StdoutPrintStream extends PrintStream {
        StdoutPrintStream(OutputStream out) {
            super(out);
        }

        @Override
        public void print(String s) {
        	int stepsBack = 3;
        	String result = "";
        	if(printStdoutSource) {
        		if(!printStdoutSourceWithWalker) {
	        		StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
	        		result += " | " + stackTrace[stepsBack].getClassName();
	        		if(printLineNumber) result += ":" + stackTrace[stepsBack].getLineNumber();
        		} else {
        			result += " | " + getClassName(stepsBack);
        		}
        	}
        	result += "] [STDOUT] " + s;
        	
        	STDOUT_LOGGER.info(result);
        }
        
        @Override
        public void print(int s) {
        	print(s+"");
        }
        
        @Override
        public void print(long s) {
        	print(s+"");
        }
        
        @Override
        public void print(float s) {
        	print(s+"");
        }
        
        @Override
        public void print(double s) {
        	print(s+"");
        }
        
        @Override
        public void print(boolean s) {
        	print(s+"");
        }
        
        @Override
        public void print(char s) {
        	print(s+"");
        }
        
        @Override
        public void print(Object s) {
        	if(s==null) print("null");
        	else print(s.toString());
        }
        
        @Override
        public void println(String s) {
        	print(s+"\n");
        }
        
        @Override
        public void println(int s) {
        	print(s+"\n");
        }
        
        @Override
        public void println(long s) {
        	print(s+"\n");
        }
        
        @Override
        public void println(float s) {
        	print(s+"\n");
        }
        
        @Override
        public void println(double s) {
        	print(s+"\n");
        }
        
        @Override
        public void println(boolean s) {
        	print(s+"\n");
        }
        
        @Override
        public void println(char s) {
        	print(s+"\n");
        }
        
        @Override
        public void println(Object s) {
        	if(s==null) print("null\n");
        	else print(s.toString()+"\n");
        }
        
        @Override
        public void println() {
        	print("\n");
        }
    }
    
    private static class ErrPrintStream extends PrintStream {
    	ErrPrintStream(OutputStream out) {
            super(out);
        }

        @Override
        public void print(String s) {
        	//System.out.println("\"" + s + "\"");
        	String result = s.trim();
        	if(result.endsWith("\n")) result = result.substring(1);
        	if(result.endsWith("\n")) result = result.substring(1);
        	if(!result.isEmpty()) SYSERR_LOGGER.error(Colors.RED + "[EXCEPTION]" + Colors.RESET + " " + result);
        }
        
        @Override
        public void print(int s) {
        	print(s+"");
        }
        
        @Override
        public void print(long s) {
        	print(s+"");
        }
        
        @Override
        public void print(float s) {
        	print(s+"");
        }
        
        @Override
        public void print(double s) {
        	print(s+"");
        }
        
        @Override
        public void print(boolean s) {
        	print(s+"");
        }
        
        @Override
        public void print(char s) {
        	print(s+"");
        }
        
        @Override
        public void print(Object s) {
        	if(s==null) print("null");
        	else print(s.toString());
        }
        
        @Override
        public void println(String s) {
        	print(s+"\n");
        }
        
        @Override
        public void println(int s) {
        	print(s+"\n");
        }
        
        @Override
        public void println(long s) {
        	print(s+"\n");
        }
        
        @Override
        public void println(float s) {
        	print(s+"\n");
        }
        
        @Override
        public void println(double s) {
        	print(s+"\n");
        }
        
        @Override
        public void println(boolean s) {
        	print(s+"\n");
        }
        
        @Override
        public void println(char s) {
        	print(s+"\n");
        }
        
        @Override
        public void println(Object s) {
        	if(s==null) print("null\n");
        	else print(s.toString()+"\n");
        }
    }
    
    public static String getClassName(int stepsBack) {
        StackWalker walker = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
        StackFrame frame = walker.walk(frames -> frames.skip(stepsBack).findFirst().orElse(null));

        if (frame != null) {
        	StringBuilder stringBuilder = new StringBuilder(frame.getDeclaringClass().getName());
        	if(printLineNumber) stringBuilder.append(":").append(frame.getLineNumber());
        	return stringBuilder.toString();
        } else return null;
    }
}
