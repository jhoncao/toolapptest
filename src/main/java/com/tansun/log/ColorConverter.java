package com.tansun.log;

import ch.qos.logback.classic.pattern.ClassicConverter;
import ch.qos.logback.classic.spi.ILoggingEvent;

public class ColorConverter extends ClassicConverter {
    
    @Override
    public String convert(ILoggingEvent event) {
        //红色
        if (event.getMessage().contains("Failed to") || event.getMessage().contains("is down") || event.getMessage().contains("Can't")) {
            return "\u001B[41m" + event.getFormattedMessage() + "\u001B[0m";
        }

        //yellow
        if (event.getMessage().contains("WAITING") || event.getMessage().contains("BLOCKED") || event.getMessage().contains("TIMED_WAITING") || event.getMessage().contains("TERMINATED") || event.getMessage().contains("is alive")) {
            return "\u001B[43m" + event.getFormattedMessage() + "\u001B[0m";
        }

        //green
        if(event.getMessage().contains("Lock Acquired") || event.getMessage().contains(" can ") || event.getMessage().contains("is ready")){
            return "\u001B[42m" + event.getFormattedMessage() + "\u001B[0m";
        }

//        if (event.getLevel().toString().equals("INFO")) {
//            return "\u001B[41m" + event.getFormattedMessage() + "\u001B[0m";
//        }

        return event.getFormattedMessage();
    }
}
