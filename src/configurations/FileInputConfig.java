package configurations;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

public class FileInputConfig implements InputConfig {
    private final String filePath;
    private final String delimiter;

    public FileInputConfig(String filePath) {
        this(filePath, ",");
    }

    public FileInputConfig(String filePath, String delimiter) {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("Input file path cannot be null or empty.");
        }
        this.filePath = filePath;
        this.delimiter = delimiter;
    }

    public String getFilePath() {
        return filePath;
    }

    @Override
    public List<Integer> getData() {
        List<Integer> data = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] tokens = line.split(delimiter);
                for (String token : tokens) {
                    String trimmed = token.trim();
                    if (!trimmed.isEmpty()) {
                        data.add(Integer.parseInt(trimmed));
                    }
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read input file: " + filePath, e);
        }
        return data;
    }
}