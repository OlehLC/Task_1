package ua.yourpackage.books;

import ua.yourpackage.books.parser.JsonAttributeCounter;
import ua.yourpackage.books.stats.StatisticsMerger;
import ua.yourpackage.books.writer.XmlStatisticsWriter;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

public class App {

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("Usage: java -jar app.jar <folderPath> <attributeName> [threads]");
            System.exit(1);
        }

        Path folder = Paths.get(args[0]);
        String attribute = args[1];
        int threads = (args.length >= 3) ? Integer.parseInt(args[2]) : Runtime.getRuntime().availableProcessors();

        JsonAttributeCounter counter = new JsonAttributeCounter();
        StatisticsMerger merger = new StatisticsMerger();
        XmlStatisticsWriter writer = new XmlStatisticsWriter();

        List<Path> jsonFiles;
        try (Stream<Path> stream = Files.list(folder)) {
            jsonFiles = stream
                    .filter(p -> p.toString().endsWith(".json"))
                    .toList();
        }

        ExecutorService executor = Executors.newFixedThreadPool(threads);
        List<Future<Map<String, Long>>> futures = new ArrayList<>();

        for (Path file : jsonFiles) {
            futures.add(executor.submit(() -> {
                try {
                    return counter.countAttributeInFile(file, attribute);
                } catch (IOException e) {
                    throw new RuntimeException("Error in file: " + file, e);
                }
            }));
        }

        Map<String, Long> globalStats = new HashMap<>();
        for (Future<Map<String, Long>> f : futures) {
            Map<String, Long> partial = f.get();
            globalStats = merger.merge(globalStats, partial);
        }

        executor.shutdown();

        Path outFile = folder.resolve("statistics_by_" + attribute + ".xml");
        writer.write(outFile, globalStats);

        System.out.println("Done. Result: " + outFile.toAbsolutePath());
    }
}
