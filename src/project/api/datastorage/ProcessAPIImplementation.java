package project.api.datastorage;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import configurations.FileInputConfig;
import configurations.FileOutputConfig;
import configurations.InputConfig;
import configurations.OutputConfig;
import project.api.datastorage.jobhandler.Data;
import project.api.datastorage.jobhandler.Location;
import project.api.datastorage.datastore.WriteResponse;

public class ProcessAPIImplementation implements CompEngDatastoreAPI{

    /*
    
    - `ProcessAPIImplementation` & Configs (Carryover from Checkpoint 2): 
        Add file-based `InputConfig` and `OutputConfig` classes in `src/` (not just in-memory lists) 
        and implement real file reading and writing in `ProcessAPIImplementation`. 
    */


    private final CompEngDatastoreAPI processAPI;
    private final String defaultOutputPath;

    public ProcessAPIImplementation(CompEngDatastoreAPI processAPI) {
    if (processAPI == null) {
        throw new IllegalArgumentException("Delegate CompEngDatastoreAPI cannot be null.");
    }
    this.processAPI = processAPI;
    this.defaultOutputPath = "output.txt";
}

    public ProcessAPIImplementation() {
        this.processAPI = this;
        this.defaultOutputPath = "output.txt";
    }


    //Instance of Input Configuration
    @Override
public List<Integer> read(InputConfig inputConfig) {
    if (processAPI != this) {
        return processAPI.read(inputConfig);
    }
    if (inputConfig == null) {
        throw new IllegalArgumentException("InputConfig cannot be null.");
    }
    if (inputConfig instanceof FileInputConfig fileConfig) {
        File file = new File(fileConfig.getFileName());
        if (!file.exists() || !file.isFile()) {
            throw new IllegalArgumentException("Input file does not exist: " + fileConfig.getFileName());
        }
    }

    List<Integer> data = inputConfig.getUserInputData();
    if (data == null) {
        throw new IllegalArgumentException("Input data list cannot be null.");
    }
    for (Integer value : data) {
        if (value == null) {
            throw new IllegalArgumentException("Input data cannot contain null elements.");
        }
    }
    return data;
}


    //Instance of Output Configuration 
   @Override
public List<String> write(OutputConfig outputConfig, List<String> data) {
    if (processAPI != this) {
        return processAPI.write(outputConfig, data);
    }
    if (outputConfig == null) {
        throw new IllegalArgumentException("OutputConfig cannot be null.");
    }
    if (data == null) {
        throw new IllegalArgumentException("Output data list cannot be null.");
    }
    for (String item : data) {
        if (item == null) {
            throw new IllegalArgumentException("Output data list cannot contain null elements.");
        }
    }
    if (outputConfig instanceof FileOutputConfig fileOutputConfig) {
        if (fileOutputConfig.getDelimiter() == null) {
            throw new IllegalArgumentException("Output delimiter cannot be null.");
        }
    }

    List<String> existingOutput = outputConfig.getDataOutput();
    if (existingOutput != null) {
        try {
            existingOutput.clear();
            existingOutput.addAll(data);
        } catch (UnsupportedOperationException ignored) {
            // Fallback if a test OutputConfig returns an unmodifiable list
        }
    }

    if (outputConfig instanceof FileOutputConfig fileOutputConfig) {
        boolean success = writeLinesToFile(fileOutputConfig.getFilePath(), data, fileOutputConfig.getDelimiter());
        if (!success) {
            return Collections.emptyList();
        }
    }

    return existingOutput != null ? existingOutput : new ArrayList<>(data);
}

    @Override
public List<Integer> readData(Location read) {
    if (read == null) {
        return Collections.emptyList();
    }

    List<Integer> integers;
    if (processAPI != this) {
        integers = processAPI.readData(read);
    } else {
        if (read.getLocationPath() == null || read.getLocationPath().isBlank()) {
            return Collections.emptyList();
        }

        integers = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(read.getLocationPath()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                for (String token : line.split(",")) {
                    String trimmed = token.trim();
                    if (!trimmed.isEmpty()) {
                        integers.add(Integer.parseInt(trimmed));
                    }
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read data from location: " + read.getLocationPath(), e);
        }
    }

    if (integers != null) {
        for (Integer value : integers) {
            if (value == null || value < 1 || value > 10000) {
                throw new IllegalArgumentException("Input value out of valid range [1, 10000]: " + value);
            }
        }
    }

    return integers;
}

    @Override
    public WriteResponse writeData(Data write) {
        if (processAPI != this) {
            return processAPI.writeData(write);
        }

        if (write == null || write.getDataContent() == null) {
            return buildWriteResponse(Collections.emptyList(), "Invalid Data object or null content.", "FAILURE");
        }

        List<Integer> content = write.getDataContent();
        List<String> formattedLines = new ArrayList<>(content.size());
        for (Integer value : content) {
            formattedLines.add(String.valueOf(value));
        }

        String targetPath = (write.getDataId() != null && !write.getDataId().isBlank())
            ? write.getDataId()
            : defaultOutputPath;

        boolean success = writeLinesToFile(targetPath, formattedLines, "\n");

        return success
            ? buildWriteResponse(content, "Successfully wrote data to " + targetPath, "SUCCESS")
            : buildWriteResponse(Collections.emptyList(), "Failed to write data to " + targetPath, "FAILURE");
    }

    private boolean writeLinesToFile(String filePath, List<String> lines, String delimiter) {
        if (filePath == null || filePath.isBlank()) {
            return false;
        }

        File file = new File(filePath);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (int i = 0; i < lines.size(); i++) {
                writer.write(lines.get(i));
                
                if (i < lines.size() - 1) {
                    writer.write(delimiter);
                }
            }
            writer.newLine();
            return true;
        } catch (IOException e) {
            System.err.println("Error writing to file " + filePath + ": " + e.getMessage());
            return false;
        }
    }

    private WriteResponse buildWriteResponse(List<Integer> output, String message, String status) {
        List<Integer> safeOutput = Collections.unmodifiableList(new ArrayList<>(output));
        return new WriteResponse() {
            @Override
            public List<Integer> getOutput() {
                return safeOutput;
            }

            @Override
            public String getMessage() {
                return message;
            }

            @Override
            public String getStatus() {
                return status;
            }
        };
    }




/* 

    private final CompEngDatastoreAPI processAPI;
    private final String defaultOutputPath;


    public ProcessAPIImplementation(CompEngDatastoreAPI processAPI) {
        this.processAPI = processAPI;
        this.defaultOutputPath = "output.txt";
    }

    
    public ProcessAPIImplementation() {
        this.processAPI = this;
        this.defaultOutputPath = "output.txt";
    }


    // Request ProcessAPI implementation to write output
    //Write to user specified location
    /* 
    @Override
    public WriteResponse writeData(Data write) {
        return processAPI.writeData(write);
    }

    //put in process api implementations
    




   

    //Read in data
    @Override
    public List<Integer> readData(Location read) {
        return processAPI.readData(read);
    }

/* 
    @Override
    public List<Integer> read(InputConfig inputConfig) {
        return processAPI.read(inputConfig);

    }

    @Override
    public List<Integer> read(InputConfig inputConfig) {
        if (processAPI != null && processAPI != this) {
            return processAPI.read(inputConfig);
            }
        if (inputConfig == null) {
            throw new IllegalArgumentException("InputConfig cannot be null.");
            }

        return inputConfig.getData();
    }



/* 
    @Override
    public boolean write(OutputConfig outputConfig, List<String> data) {
        return processAPI.write(outputConfig, data);

    }

    
    @Override
    public List<String> write(OutputConfig outputConfig, List<String> data) {
        if (processAPI != null && processAPI != this) {
            return processAPI.write(outputConfig, data);
            }

        if (outputConfig == null || data == null) {
            return false;
            }   

        List<String> existingOutput = outputConfig.getDataOutput();
        if (existingOutput != null) {
            existingOutput.clear();
            existingOutput.addAll(data);
            }

        if (outputConfig instanceof FileOutputConfig fileOutputConfig) {
            return writeLinesToFile(fileOutputConfig.getFilePath(), data, fileOutputConfig.getDelimiter());
        }

        return true;
    }

    private boolean writeLinesToFile(String filePath, List<String> lines, String delimiter) {
        if (filePath == null || filePath.isBlank()) {
            return false;
        }

        File file = new File(filePath);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (int i = 0; i < lines.size(); i++) {
                writer.write(lines.get(i));
                if (i < lines.size() - 1) {
                    writer.write(delimiter);
                }
            }
            writer.newLine();
            return true;
        } catch (IOException e) {
            System.err.println("Error writing to file " + filePath + ": " + e.getMessage());
            return false;
        }
    }

*/

    
    
}
