//public class Checkpoint5UnitTest {
    //Check that validation logic for process api implementation works correctly 
    

    
    
//}
/*public class Checkpoint5UnitTest {
     //Check that validation logic for process api implementation works correctly 
     
}*/
 
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import configurations.FileInputConfig;
import configurations.FileOutputConfig;
import configurations.InputConfig;
import configurations.OutputConfig;
import project.api.datastorage.ProcessAPIImplementation;
import project.api.datastorage.datastore.WriteResponse;
import project.api.datastorage.jobhandler.Data;
import project.api.datastorage.jobhandler.Location;

public class Checkpoint5UnitTest {

    /**
     * Verifies constructor rejects a null delegate CompEngDatastoreAPI.
     */
    @Test
    public void testConstructorRejectsNullDelegate() {
        assertThrows(IllegalArgumentException.class, () -> new ProcessAPIImplementation(null));
    }

    /**
     * Verifies read(InputConfig) rejects null configs, missing files,
     * and input lists containing null elements.
     */
    @Test
    public void testReadValidation() throws Exception {
        ProcessAPIImplementation processAPI = new ProcessAPIImplementation();

        // Null InputConfig
        assertThrows(IllegalArgumentException.class, () -> processAPI.read(null));

        // Non-existent file in FileInputConfig
        InputConfig missingFileConfig = new FileInputConfig("non_existent_input_file_12345.txt");
        assertThrows(IllegalArgumentException.class, () -> processAPI.read(missingFileConfig));

        // InputConfig returning a list with a null element
        InputConfig nullElementConfig = () -> Arrays.asList(12, null, 120);
        assertThrows(IllegalArgumentException.class, () -> processAPI.read(nullElementConfig));

        // Valid FileInputConfig passes validation
        Path validFile = Files.createTempFile("valid_input", ".txt");
        try {
            Files.writeString(validFile, "12,120,840");
            assertEquals(List.of(12, 120, 840), processAPI.read(new FileInputConfig(validFile.toString())));
        } finally {
            Files.deleteIfExists(validFile);
        }
    }

    /**
     * Verifies write(OutputConfig, List<String>) rejects null configs, null delimiters,
     * null data lists, and null elements inside the data list.
     */
    @Test
    public void testWriteValidation() throws Exception {
        ProcessAPIImplementation processAPI = new ProcessAPIImplementation();
        Path outputFile = Files.createTempFile("valid_output", ".txt");

        try {
            OutputConfig validOutputConfig = new FileOutputConfig(outputFile.toString(), ",");

            // Null OutputConfig
            assertThrows(IllegalArgumentException.class, () -> processAPI.write(null, List.of("1", "3")));

            // Null data list
            assertThrows(IllegalArgumentException.class, () -> processAPI.write(validOutputConfig, null));

            // Null element inside data list
            assertThrows(IllegalArgumentException.class,
                () -> processAPI.write(validOutputConfig, Arrays.asList("1", null, "3")));

            // Null delimiter inside FileOutputConfig
            OutputConfig nullDelimiterConfig = new FileOutputConfig(outputFile.toString(), null);
            assertThrows(IllegalArgumentException.class,
                () -> processAPI.write(nullDelimiterConfig, List.of("1", "3")));

            // Valid write passes validation and writes file
            List<String> result = processAPI.write(validOutputConfig, List.of("1", "3", "8"));
            assertEquals(List.of("1", "3", "8"), result);
            assertEquals("1,3,8", Files.readString(outputFile).trim());
        } finally {
            Files.deleteIfExists(outputFile);
        }
    }

    /**
     * Verifies readData(Location) handles invalid locations and file contents:
     * null or blank paths produce no data, missing files fail with an
     * UncheckedIOException, and non-integer values fail validation.
     */
    @Test
    public void testReadDataValidation() throws Exception {
        ProcessAPIImplementation processAPI = new ProcessAPIImplementation();

        assertEquals(Collections.emptyList(), processAPI.readData(null));

        Location nullPathLocation = new Location() {
            @Override
            public String getLocationId() {
                return "null-path";
            }

            @Override
            public String getLocationPath() {
                return null;
            }
        };
        assertEquals(Collections.emptyList(), processAPI.readData(nullPathLocation));

        Location blankPathLocation = new Location() {
            @Override
            public String getLocationId() {
                return "blank-path";
            }

            @Override
            public String getLocationPath() {
                return "   ";
            }
        };
        assertEquals(Collections.emptyList(), processAPI.readData(blankPathLocation));

        Path missingFile = Files.createTempDirectory("process-api-validation")
            .resolve("missing-input.txt");
        assertThrows(UncheckedIOException.class,
            () -> processAPI.readData(locationAt(missingFile.toString())));

        Path malformedFile = Files.createTempFile("malformed_input", ".txt");
        try {
            Files.writeString(malformedFile, "12,not-an-integer,120");
            assertThrows(NumberFormatException.class,
                () -> processAPI.readData(locationAt(malformedFile.toString())));
        } finally {
            Files.deleteIfExists(malformedFile);
            Files.deleteIfExists(missingFile.getParent());
        }
    }

    private Location locationAt(String path) {
        return new Location() {
            @Override
            public String getLocationId() {
                return path;
            }

            @Override
            public String getLocationPath() {
                return path;
            }
        };
    }
}

