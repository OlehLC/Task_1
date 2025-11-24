package ua.yourpackage.books.stats;

import java.util.HashMap;
import java.util.Map;

public class StatisticsMerger {

    public Map<String, Long> merge(Map<String, Long> base, Map<String, Long> other) {
        Map<String, Long> result = new HashMap<>(base);
        for (Map.Entry<String, Long> e : other.entrySet()) {
            result.merge(e.getKey(), e.getValue(), Long::sum);
        }
        return result;
    }
}
