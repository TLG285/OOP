package org.poo.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;

import java.util.Comparator;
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
        StreamSupport.stream(commerciants.spliterator(), false)
                .sorted(Comparator.comparing(node
                        -> node.get("commerciant").asText()))
                .forEach(sortedCommerciants::add);

        return sortedCommerciants;
    }
}
