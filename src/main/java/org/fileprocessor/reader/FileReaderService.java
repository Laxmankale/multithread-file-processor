package org.fileprocessor.reader;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class FileReaderService {

    private static final Logger logger = LogManager.getLogger(FileReaderService.class);

    public List<List<String>> readFileInChunks(String filePath, int chunkSize) {
        List<List<String>> chunks = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {

            String line;
            List<String> currentChunk = new ArrayList<>();

            while ((line = br.readLine()) != null) {
                currentChunk.add(line);

                if (currentChunk.size() == chunkSize) {
                    chunks.add(new ArrayList<>(currentChunk));
                    logger.info("Chunk created with size: {}", chunkSize);
                    currentChunk.clear();
                }
            }

            // Add remaining lines
            if (!currentChunk.isEmpty()) {
                chunks.add(currentChunk);
                logger.info("Final chunk created with size: {}", currentChunk.size());
            }

        } catch (Exception e) {
            logger.error("Error reading file", e);
        }

        return chunks;
    }
}
