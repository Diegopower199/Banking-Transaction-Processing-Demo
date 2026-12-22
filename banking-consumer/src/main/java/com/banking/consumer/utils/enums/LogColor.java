package com.banking.consumer.utils.enums;

public enum LogColor {

    RED("\u001B[31m"),
    GREEN("\u001B[32m"),
    YELLOW("\u001B[33m"),
    BLUE("\u001B[34m"),
    MAGENTA("\u001B[35m"),
    CYAN("\u001B[36m"),
    WHITE("\u001B[37m");

    private static final String RESET = "\u001B[0m";

    private final String ansiCode;

    LogColor(String ansiCode) {
        this.ansiCode = ansiCode;
    }

    /**
     * Applies the selected ANSI color to a message
     * and restores the original color afterward.
     *
     * @param message Message to be colored.
     * @return Formatted message with ANSI color codes.
     */
    public String format(String message) {
        return ansiCode + message + RESET;
    }
}
