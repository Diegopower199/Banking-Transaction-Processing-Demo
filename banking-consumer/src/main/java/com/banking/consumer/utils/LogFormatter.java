package com.banking.consumer.utils;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import com.banking.consumer.utils.enums.LogColor;

/**
 * Utility class responsible for formatting transaction log blocks.
 */
public final class LogFormatter {

    private static final int BLOCK_WIDTH = 60;
    private static final String SEPARATOR = "=".repeat(BLOCK_WIDTH);
    private static final String NEW_LINE = System.lineSeparator();
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private LogFormatter() {
    }

    /**
     * Builds a transaction log block with a centered title and aligned fields.
     *
     * @param title            Block title.
     * @param titleColor       Color of the title and separators.
     * @param transactionId    Transaction identifier.
     * @param message          Description of the operation.
     * @param topic            Optional Kafka topic.
     * @param additionalFields Additional formatted fields, in display order.
     * @return Formatted transaction log block.
     */
    public static String formatBlock(
            String title,
            LogColor titleColor,
            String transactionId,
            String message,
            String topic,
            String... additionalFields) {

        String separator = titleColor.format(SEPARATOR);
        String centeredTitle = " ".repeat(Math.max(0, (BLOCK_WIDTH - title.length()) / 2)) + title;

        StringBuilder block = new StringBuilder()
                .append(separator).append(NEW_LINE)
                .append(titleColor.format(centeredTitle)).append(NEW_LINE)
                .append(separator).append(NEW_LINE)
                .append(formatField("Timestamp", LocalTime.now().format(TIMESTAMP_FORMAT))).append(NEW_LINE)
                .append(formatField("Transaction ID", transactionId)).append(NEW_LINE)
                .append(formatField("Message", message)).append(NEW_LINE);

        if (topic != null && !topic.isBlank()) {
            block.append(formatField("Topic", topic)).append(NEW_LINE);
        }

        for (String field : additionalFields) {
            if (!field.isEmpty()) {
                block.append(field).append(NEW_LINE);
            }
        }

        return block.append(separator).toString();
    }

    /**
     * Formats a field with a white, aligned label and preserves its value color.
     *
     * @param name  Field name.
     * @param value Field value.
     * @return Formatted log field.
     */
    public static String formatField(String name, Object value) {
        return LogColor.WHITE.format(" %-15s:".formatted(name)) + " " + value;
    }

    public static String formatBatchBlock(String... fields) {

        String title = "SPRING BATCH";
        String separator = LogColor.YELLOW.format(SEPARATOR);
        String centeredTitle = " ".repeat((BLOCK_WIDTH - title.length()) / 2) + title;

        StringBuilder block = new StringBuilder()
                .append(separator).append(NEW_LINE)
                .append(LogColor.YELLOW.format(centeredTitle)).append(NEW_LINE)
                .append(separator).append(NEW_LINE)
                .append(formatField("Timestamp", LocalTime.now().format(TIMESTAMP_FORMAT)))
                .append(NEW_LINE);

        for (String field : fields) {
            block.append(field).append(NEW_LINE);
        }

        return block.append(separator).toString();
    }
}
