package ua.yourpackage.books;

import org.junit.jupiter.api.Test;
import ua.yourpackage.books.parser.JsonAttributeCounter;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class JsonAttributeCounterTest {

    @Test
    void testGenreCounting() throws Exception {
        String json = """
            [
              {
                "title": "1984",
                "author": "George Orwell",
                "yearPublished": 1949,
                "genres": "Dystopian, Political Fiction"
              },
              {
                "title": "Pride and Prejudice",
                "author": "Jane Austen",
                "yearPublished": 1813,
                "genres": "Romance, Satire"
              },
              {
                "title": "Romeo and Juliet",
                "author": "William Shakespeare",
                "yearPublished": 1597,
                "genres": "Romance, Tragedy"
              }
            ]
            """;

        JsonAttributeCounter counter = new JsonAttributeCounter();
        Map<String, Long> stats = counter.countAttributeInStream(
                new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)),
                "genres"
        );

        assertEquals(2L, stats.get("Romance"));
        assertEquals(1L, stats.get("Dystopian"));
        assertEquals(1L, stats.get("Political Fiction"));
        assertEquals(1L, stats.get("Satire"));
        assertEquals(1L, stats.get("Tragedy"));
    }
}
