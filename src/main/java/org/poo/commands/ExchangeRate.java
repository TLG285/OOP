package org.poo.commands;

import lombok.Getter;
import lombok.Setter;
import org.poo.fileio.ExchangeInput;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;


@Getter
@Setter
public class ExchangeRate {
    private Map<String, Map<String, Double>> adjacencyList;

    public ExchangeRate() {
        this.adjacencyList =
                new HashMap<String, Map<String, Double>>();
    }

    public ExchangeRate(final ExchangeInput[] input) {
        this();
        for (int i = 0; i < input.length; i++) {
            addEdge(input[i].getFrom(), input[i].getTo(), input[i].getRate());
            addEdge(input[i].getTo(), input[i].getFrom(),
                    1 / input[i].getRate());
        }
    }

    /**
     * @param src
     * @param dest
     * @param rate metoda ce adauga o legatura dubla cu costul aferent conversiei
     */
    public void addEdge(final String src, final String dest, final double rate) {
        adjacencyList.putIfAbsent(src, new HashMap<>());
        adjacencyList.get(src).put(dest, rate);
    }

    /**
     * Finds the best exchange rate from one currency to another
     * using a shortest-path algorithm (Dijkstra's algorithm).
     *
     * @param src  The source currency.
     * @param dest The destination currency.
     * @return The best exchange rate between the two currencies, or null if no path exists.
     */
    public Double findExchangeRate(final String src, final String dest) {
        if (src.equals(dest)) {
            return 1.0;
        }
        if (!adjacencyList.containsKey(src) || !adjacencyList.containsKey(dest)) {
            return null;
        }
        Map<String, Double> distances = new HashMap<>();
        for (String node : adjacencyList.keySet()) {
            distances.put(node, Double.MAX_VALUE);
        }
        distances.put(src, 1.0);
        PriorityQueue<String> queue =
<<<<<<< HEAD
            new PriorityQueue<>(Comparator.comparingDouble(distances::get));
=======
                new PriorityQueue<>(Comparator.comparingDouble(distances::get));
>>>>>>> 6899407 (Nu merg testele 19 si 20, probleme la balance)
        queue.add(src);
        while (!queue.isEmpty()) {
            String current = queue.poll();
            for (Map.Entry<String, Double> neighbor : adjacencyList.get(current).entrySet()) {
                String neighborNode = neighbor.getKey();
                double newDist = distances.get(current) * neighbor.getValue();
                if (newDist < distances.get(neighborNode)) {
                    distances.put(neighborNode, CreateCommands.createFormatConversion(newDist));
                    queue.add(neighborNode);
                }
            }
        }
        return distances.get(dest) == Double.MAX_VALUE ? null : distances.get(dest);
    }


}
