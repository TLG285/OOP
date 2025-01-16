package org.poo.report;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.HashMap;

public final class Report {
    private Report() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Filters transactions within a given timestamp range.
     *
     * @param report the input ArrayNode of transactions.
     * @param start  the starting timestamp (inclusive).
     * @param stop   the ending timestamp (inclusive).
     * @return an ArrayNode of filtered transactions or an empty ArrayNode if no matches are found.
     */
    public static ArrayNode report(final ArrayNode report, final int start,
                                   final int stop) {
        ArrayNode outputArray = report.deepCopy();
        boolean empty = true;
        ArrayNode filteredOutputArray = new ObjectMapper().createArrayNode();
        for (JsonNode transaction : outputArray) {
            int timestamp = transaction.has("timestamp")
                    ? transaction.get("timestamp").asInt() : -1;
            if (timestamp >= start && timestamp <= stop) {
                filteredOutputArray.add(transaction);
                empty = false;
            }
            if (timestamp >= stop && !empty) {
                return filteredOutputArray;
            }
        }
        return filteredOutputArray;
    }

    /**
     * Filters "Card payment" transactions within a given timestamp range.
     *
     * @param report the input ArrayNode of transactions.
     * @param start  the starting timestamp (inclusive).
     * @param stop   the ending timestamp (inclusive).
     * @return an ArrayNode of matching transactions or an empty ArrayNode if no matches are found.
     */
    public static ArrayNode spendingReportTransactions(final ArrayNode report, final int start,
                                                       final int stop) {
        ArrayNode outputArray = report.deepCopy();
        boolean empty = true;
        ArrayNode filteredOutputArray = new ObjectMapper().createArrayNode();
        for (JsonNode transaction : outputArray) {
            int timestamp = transaction.has("timestamp")
                    ? transaction.get("timestamp").asInt() : -1;
            if (timestamp >= start && timestamp <= stop) {
                String description = transaction.has("description")
                        ? transaction.get("description").asText() : "";
                if (description.equals("Card payment")) {
                    filteredOutputArray.add(transaction);
                    empty = false;
                }
            }
            if (timestamp >= stop && !empty) {
                return filteredOutputArray;
            }
        }
        return filteredOutputArray;
    }

    /**
     * Filters "Card payment" transactions within a timestamp range.
     * Returns an ArrayNode with "commerciant" and "total" fields or an empty ArrayNode.
     *
     * @param report transactions; @param start start timestamp; @param stop end timestamp.
     * @return filtered transactions summary.
     */
    public static ArrayNode spendingReportCommerciants(final ArrayNode report,
                                                       final int start, final int stop) {
        HashMap<String, Double> commerciants;
        commerciants = new HashMap<>();
        ArrayNode outputArray = report.deepCopy();
        boolean empty = true;
        ArrayNode filteredOutputArray = new ObjectMapper().createArrayNode();
        for (JsonNode transaction : outputArray) {
            int timestamp = transaction.has("timestamp")
                    ? transaction.get("timestamp").asInt() : -1;
            if (timestamp >= start && timestamp <= stop) {
                String description = transaction.has("description")
                        ? transaction.get("description").asText() : "";
                if (description.equals("Card payment")) {
                    ObjectNode spendingReportOutput = new ObjectMapper().createObjectNode();
                    spendingReportOutput.put("commerciant",
                                        transaction.get("commerciant").asText());
                    spendingReportOutput.put("total",
                                        transaction.get("amount").asDouble());
                    filteredOutputArray.add(spendingReportOutput);
                    empty = false;
                }
            }
            if (timestamp >= stop && !empty) {

                return filteredOutputArray;
            }
        }
        return filteredOutputArray;
    }
}
