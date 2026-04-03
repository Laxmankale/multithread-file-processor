package org.fileprocessor.reader;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.fileprocessor.model.StatsResult;
import org.fileprocessor.worker.FileChunkProcessor;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

public class FileReaderService {
    private static final Logger logger = LogManager.getLogger(FileReaderService.class);

    public List<Future<StatsResult>> processFile(
            String filePath,
            int chunkSize,
            ExecutorService executor
    ) {

        List<Future<StatsResult>> futures = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {

            String line;
            List<String> currentChunk = new ArrayList<>();

            while ((line = br.readLine()) != null) {
                currentChunk.add(line);

                if (currentChunk.size() == chunkSize) {

                    futures.add(executor.submit(
                            new FileChunkProcessor(new ArrayList<>(currentChunk))
                    ));

                    logger.info("Submitted chunk of size: {}", chunkSize);

                    currentChunk.clear();
                }
            }

            if (!currentChunk.isEmpty()) {
                futures.add(executor.submit(
                        new FileChunkProcessor(currentChunk)
                ));
                logger.info("Submitted final chunk of size: {}", currentChunk.size());
            }

        } catch (Exception e) {
            logger.error("Error reading file", e);
        }

        return futures;
    }

}
