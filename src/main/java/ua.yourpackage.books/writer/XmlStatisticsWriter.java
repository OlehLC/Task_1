package ua.yourpackage.books.writer;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class XmlStatisticsWriter {

    public void write(Path outputFile, Map<String, Long> stats) throws IOException {
        List<Map.Entry<String, Long>> entries = stats.entrySet()
                .stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry::getKey))
                .toList();

        try (Writer writer = Files.newBufferedWriter(outputFile, StandardCharsets.UTF_8)) {
            writer.write("<statistics>\n");
            for (Map.Entry<String, Long> e : entries) {
                writer.write("  <item>\n");
                writer.write("    <value>" + escapeXml(e.getKey()) + "</value>\n");
                writer.write("    <count>" + e.getValue() + "</count>\n");
                writer.write("  </item>\n");
            }
            writer.write("</statistics>\n");
        }
    }

    private String escapeXml(String s) {
        return s
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
