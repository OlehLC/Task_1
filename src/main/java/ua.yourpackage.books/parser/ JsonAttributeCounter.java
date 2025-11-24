package ua.yourpackage.books.parser;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class JsonAttributeCounter {

    private final JsonFactory jsonFactory = new JsonFactory();

    public Map<String, Long> countAttributeInFile(Path file, String attributeName) throws IOException {
        try (InputStream in = Files.newInputStream(file);
             JsonParser parser = jsonFactory.createParser(in)) {

            Map<String, Long> counts = new HashMap<>();

            if (parser.nextToken() != JsonToken.START_ARRAY) {
                throw new IOException("Root element must be JSON array in file: " + file);
            }

            while (parser.nextToken() == JsonToken.START_OBJECT) {
                processSingleObject(parser, attributeName, counts);
            }

            return counts;
        }
    }

    private void processSingleObject(JsonParser parser,
                                     String attributeName,
                                     Map<String, Long> counts) throws IOException {
        String attrValue = null;

        while (parser.nextToken() != JsonToken.END_OBJECT) {
            String fieldName = parser.getCurrentName();
            parser.nextToken();

            if (attributeName.equals(fieldName)) {

                attrValue = parser.getValueAsString();
            } else {

                parser.skipChildren();
            }
        }

        if (attrValue != null) {
            addValueToCounts(attrValue, counts);
        }
    }

    private void addValueToCounts(String rawValue, Map<String, Long> counts) {
        if (rawValue.contains(",")) {
            String[] parts = rawValue.split(",");
            for (String p : parts) {
                String v = p.trim();
                if (!v.isEmpty()) {
                    counts.merge(v, 1L, Long::sum);
                }
            }
        } else {
            String v = rawValue.trim();
            if (!v.isEmpty()) {
                counts.merge(v, 1L, Long::sum);
            }
        }
    }
}
