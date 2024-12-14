package org.poo.report;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

public class Report {
    public static ArrayNode report(ArrayNode report, int start, int stop) {
        ArrayNode outputArray = new ObjectMapper().createArrayNode();
        outputArray = report.deepCopy();
        boolean empty = true;
        // Create a new ObjectNode for the filtered transactions
        ArrayNode filteredOutputArray = new ObjectMapper().createArrayNode();
        // Filter transactions with timestamp 15 and 16
        for (JsonNode transaction : outputArray) {
            int timestamp = transaction.has("timestamp") ? transaction.get("timestamp").asInt() : -1;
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

    public static ObjectNode spendingReport(String report) {
        return null;
    }
}
