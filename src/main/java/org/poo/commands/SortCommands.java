package org.poo.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;

import java.util.Comparator;
import java.util.stream.StreamSupport;

public class SortCommands {
    public static ArrayNode sortCommerciants(ArrayNode commerciants) {
        // Create an ObjectMapper instance
        ObjectMapper objectMapper = new ObjectMapper();

        // Create a new ArrayNode to hold the sorted result
        ArrayNode sortedCommerciants = objectMapper.createArrayNode();

        // Sort the ArrayNode by the "commerciant" field
        StreamSupport.stream(commerciants.spliterator(), false)
                .sorted(Comparator.comparing(node -> node.get("commerciant").asText()))
                .forEach(sortedCommerciants::add);

        return sortedCommerciants;
    }
}
