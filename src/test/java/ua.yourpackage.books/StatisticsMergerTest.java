package ua.yourpackage.books;

import org.junit.jupiter.api.Test;
import ua.yourpackage.books.stats.StatisticsMerger;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class StatisticsMergerTest {

    @Test
    void testMerge() {
        StatisticsMerger merger = new StatisticsMerger();

        Map<String, Long> a = Map.of("Romance", 2L, "Dystopian", 1L);
        Map<String, Long> b = Map.of("Romance", 1L, "Tragedy", 3L);

        Map<String, Long> merged = merger.merge(a, b);

        assertEquals(3L, merged.get("Romance"));
        assertEquals(1L, merged.get("Dystopian"));
        assertEquals(3L, merged.get("Tragedy"));
    }
}
