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
        this.adjacencyList = new HashMap<String, Map<String, Double>>();
    }

    public ExchangeRate(ExchangeInput[] input) {
        this(); // Calls the default constructor to initialize adjacencyList
        for (int i = 0; i < input.length; i++) {
            addEdge(input[i].getFrom(), input[i].getTo(), input[i].getRate());
            addEdge(input[i].getTo(), input[i].getFrom(), 1 / input[i].getRate());
        }
    }

    /**
     * @param src
     * @param dest
     * @param rate metoda ce adauga o legatura dubla cu costul aferent conversiei
     */
    public void addEdge(String src, String dest, double rate) {
        adjacencyList.putIfAbsent(src, new HashMap<>());
        adjacencyList.get(src).put(dest, rate);
    }

    public Double GetCost(String src, String dest) {
        if (adjacencyList.containsKey(src) && adjacencyList.containsKey(dest)) {
            System.out.println();
            return adjacencyList.get(src).get(dest);
        } else {
            return null;
        }
    }

    /**
     * @param src
     * @param dest
     * @return
     * metoda ce intorace rata de conversie dintre doua tipuri de currency
     */
    public Double findExchangeRate(String src, String dest) {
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
        PriorityQueue<String> queue = new PriorityQueue<>(Comparator.comparingDouble(distances::get));
        queue.add(src);
        while (!queue.isEmpty()) {
            String current = queue.poll();
            // Iterăm vecinii nodului curent
            for (Map.Entry<String, Double> neighbor : adjacencyList.get(current).entrySet()) {
                String neighborNode = neighbor.getKey();
                double newDist = distances.get(current) * neighbor.getValue();
                // Actualizăm costul doar dacă am găsit o rută mai ieftină
                if (newDist < distances.get(neighborNode)) {
                    distances.put(neighborNode, newDist);
                    queue.add(neighborNode);
                }
            }
        }
        return distances.get(dest) == Double.MAX_VALUE ? null : distances.get(dest);
    }


}
