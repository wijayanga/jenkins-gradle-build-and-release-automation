package org.example;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.util.Strings;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;

public class SampleFileCreator {

    private static final Logger LOGGER = LogManager.getLogger(SampleFileCreator.class);

    public static void fileWriter(String inputFilePath) {
        if (Strings.isEmpty(inputFilePath)) {
            LOGGER.error("File empty or null.");
            return;
        }
        try {
            File file = Path.of(inputFilePath).toFile();
            // Check if the file already exists
            if (file.createNewFile()) {
                LOGGER.debug("File created: {}", file.getAbsolutePath());

                // Write content to the file
                FileWriter writer = new FileWriter(file);
                writer.write("Hello, this is a sample file.");
                writer.close();
                LOGGER.debug("Successfully wrote to the file.");
            } else {
                LOGGER.debug("File already exists: {}", file.getAbsolutePath());
            }
        } catch (IOException e) {
            LOGGER.error("An error occurred: {}", e.getMessage());
        }
    }
}
