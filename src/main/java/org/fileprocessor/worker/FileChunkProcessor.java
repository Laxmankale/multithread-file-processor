package org.fileprocessor.worker;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.fileprocessor.model.StatsResult;

import java.util.List;
import java.util.concurrent.Callable;

public class FileChunkProcessor implements Callable<StatsResult> {

    private static final Logger logger = LogManager.getLogger(FileChunkProcessor.class);

    private List<String> lines;

    public FileChunkProcessor(List<String> lines) {
        this.lines = lines;
    }

    @Override
    public StatsResult call() {

        double total = 0;
        double max = Double.MIN_VALUE;
        int count = 0;

        for (String line : lines) {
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

        logger.info("Processed chunk by thread: {}", Thread.currentThread().getName());

        return new StatsResult(total, max, count);
    }
}
