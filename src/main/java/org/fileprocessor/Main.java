package org.fileprocessor;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.fileprocessor.model.StatsResult;
import org.fileprocessor.reader.FileReaderService;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.List;
import java.util.concurrent.*;

public class Main {

    private static final Logger logger = LogManager.getLogger(Main.class);

    private static final int THREAD_POOL_SIZE = 4;
    private static final int CHUNK_SIZE = 1000;
    private static final String FILE_PATH = "data.csv";

    public static void main(String[] args) {

        logger.info("Application started");

        try {
            long startSingle = System.currentTimeMillis();

            StatsResult singleResult = processSingleThread(FILE_PATH);

            long endSingle = System.currentTimeMillis();

            System.out.println("----- SINGLE THREAD -----");
            System.out.println("Time: " + (endSingle - startSingle) + " ms");


            long startMulti = System.currentTimeMillis();

            ExecutorService executor = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
            FileReaderService reader = new FileReaderService();

            List<Future<StatsResult>> futures =
                    reader.processFile(FILE_PATH, CHUNK_SIZE, executor);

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

            long endMulti = System.currentTimeMillis();

            System.out.println("----- MULTI THREAD -----");
            System.out.println("Time: " + (endMulti - startMulti) + " ms");


            // ===== FINAL RESULTS =====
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

    private static StatsResult processSingleThread(String filePath) {

        double total = 0;
        double max = Double.MIN_VALUE;
        int count = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {

            String line;

            while ((line = br.readLine()) != null) {
                try {
                    String[] parts = line.split(",");
                    double salary = Double.parseDouble(parts[3]);

                    total += salary;
                    max = Math.max(max, salary);
                    count++;

                } catch (Exception e) {
                    logger.error("Invalid row: {}", line);
                }
            }

        } catch (Exception e) {
            logger.error("Error in single-thread processing", e);
        }

        return new StatsResult(total, max, count);
    }
}