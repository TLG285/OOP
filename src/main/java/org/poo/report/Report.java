package org.poo.report;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class Report {
    public static ArrayNode report(ArrayNode report, int start, int stop) {
        ArrayNode outputArray = new ObjectMapper().createArrayNode();
        outputArray = report.deepCopy();
        boolean empty = true;
        ArrayNode filteredOutputArray = new ObjectMapper().createArrayNode();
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

    public static ArrayNode spendingReportTransactions(ArrayNode report, int start, int stop) {
        ArrayNode outputArray = new ObjectMapper().createArrayNode();
        outputArray = report.deepCopy();
        boolean empty = true;
        ArrayNode filteredOutputArray = new ObjectMapper().createArrayNode();
        for (JsonNode transaction : outputArray) {
            int timestamp = transaction.has("timestamp") ? transaction.get("timestamp").asInt() : -1;
            if (timestamp >= start && timestamp <= stop) {
                String description = transaction.has("description") ? transaction.get("description").asText() : "";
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

    public static ArrayNode spendingReportCommerciants(ArrayNode report, int start, int stop) {
        ArrayNode outputArray = new ObjectMapper().createArrayNode();
        outputArray = report.deepCopy();
        boolean empty = true;
        ArrayNode filteredOutputArray = new ObjectMapper().createArrayNode();
        for (JsonNode transaction : outputArray) {
            int timestamp = transaction.has("timestamp") ? transaction.get("timestamp").asInt() : -1;
            if (timestamp >= start && timestamp <= stop) {
                String description = transaction.has("description") ? transaction.get("description").asText() : "";
                if (description.equals("Card payment")) {
                    //o sa trebuiasca sa adaug custom, doar anumite campuri
                    ObjectNode spendingReportOutput = new ObjectMapper().createObjectNode();
                    spendingReportOutput.put("commerciant", transaction.get("commerciant").asText());
                    spendingReportOutput.put("total", transaction.get("amount").asDouble());
                    filteredOutputArray.add(spendingReportOutput);
                    empty = false;
                }
            }
            if (timestamp >= stop && !empty) {
//                List<JsonNode> nodeList = new ArrayList<>();
//                filteredOutputArray.forEach(nodeList::add);
//
//                // Sort the list by a specific field, e.g., "age"
//                nodeList.sort(Comparator.comparingInt(node -> node.get("age").asInt()));
//                // Clear the original ArrayNode and rebuild it with the sorted elements
//                filteredOutputArray.removeAll();
//                nodeList.forEach(filteredOutputArray::add);
                // Sort the JSONArrayNode
                //
                return filteredOutputArray;
            }
        }
        return filteredOutputArray;
    }
}
