package org.fileprocessor;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.fileprocessor.model.StatsResult;
import org.fileprocessor.reader.FileReaderService;
import org.fileprocessor.worker.FileChunkProcessor;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class Main {

    private static final Logger logger = LogManager.getLogger(Main.class);

    private static final int THREAD_POOL_SIZE = 4;
    private static final int CHUNK_SIZE = 2;
    private static final String FILE_PATH = "data.csv";

    public static void main(String[] args) {

        logger.info("Application started");

        try {
            FileReaderService reader = new FileReaderService();
            List<List<String>> chunks = reader.readFileInChunks(FILE_PATH, CHUNK_SIZE);

            logger.info("Total chunks created: {}", chunks.size());

            ExecutorService executor = Executors.newFixedThreadPool(THREAD_POOL_SIZE);

            List<Future<StatsResult>> futures = new ArrayList<>();

            for (List<String> chunk : chunks) {
                futures.add(executor.submit(new FileChunkProcessor(chunk)));
            }

            double total = 0;
            double max = Double.MIN_VALUE;
            int count = 0;

            for (Future<StatsResult> future : futures) {
                try {
                    StatsResult result = future.get();

                    total += result.totalSalary;
                    max = Math.max(max, result.maxSalary);
                    count += result.count;

                } catch (Exception e) {
                    logger.error("Error processing chunk", e);
                }
            }

            executor.shutdown();

            double avg = (count == 0) ? 0 : total / count;

            logger.info("Processing completed");

            System.out.println("===== FINAL RESULTS =====");
            System.out.println("Total Salary: " + total);
            System.out.println("Average Salary: " + avg);
            System.out.println("Max Salary: " + max);

        } catch (Exception e) {
            logger.error("Application failed", e);
        }
    }
}