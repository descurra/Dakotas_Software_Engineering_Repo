package configurations;

import java.util.ArrayList;
import java.util.List;

public class FileOutputConfig implements OutputConfig {
    private final String filePath;
    private final String delimiter;
    private final List<String> dataOutput;

    public FileOutputConfig(String filePath) {
        this(filePath, "\n");
    }

    public FileOutputConfig(String filePath, String delimiter) {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("Output file path cannot be null or empty.");
        }
        this.filePath = filePath;
        this.delimiter = delimiter;
        this.dataOutput = new ArrayList<>();
    }

    public String getFilePath() {
        return filePath;
    }

    public String getDelimiter() {
        return delimiter;
    }

    @Override
    public List<String> getDataOutput() {
        return dataOutput;
    }

    public String getFileName() {
        return filePath;
    }
}