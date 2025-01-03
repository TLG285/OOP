package org.poo.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public final class SortCommands {
    private SortCommands() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * @return sorts an arraynode by the commerciants field alphabetically
     */
    public static ArrayNode sortCommerciants(final ArrayNode commerciants) {
        ObjectMapper objectMapper = new ObjectMapper();
        ArrayNode sortedCommerciants = objectMapper.createArrayNode();
        Map<String, Double> groupedData = StreamSupport.stream(commerciants.spliterator(), false)
                .collect(Collectors.groupingBy(
                        node -> node.get("commerciant").asText(),
                        Collectors.summingDouble(node -> node.get("total").asDouble())
                ));

        // Create a new JSON structure for the grouped data
        ArrayNode groupedCommerciants = objectMapper.createArrayNode();
        groupedData.forEach((commerciant, total) -> {
            ObjectNode commerciantNode = objectMapper.createObjectNode();
            commerciantNode.put("commerciant", commerciant);
            commerciantNode.put("total", total);
            groupedCommerciants.add(commerciantNode);
        });

        return groupedCommerciants;

    }
}
