import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import configurations.InputConfig;
import configurations.OutputConfig;
import project.api.computation.ConceptualAPIImplementation;
import project.api.coordination.NetworkAPIImplementation;
import project.api.coordination.jobhandler.JobResponse;
import project.api.coordination.user.JobRequest;
import project.api.datastorage.ProcessAPIImplementation;

public class Checkpoint5IntegrationTest {
    //check exception handling

    //verify that if an exception is thrown in one component,
    //it correctly gets caught and transformed into something 
    // that is not an exception as a return value
    @TempDir
    Path tempDir;

    /**
     * A malformed input value causes the file input component to throw while
     * reading. The Network API should catch it and return a failed JobResponse.
     */
    @Test
    public void processApiExceptionBecomesFailureResponse() throws Exception {
        Path inputFile = tempDir.resolve("malformed-input.txt");
        Path outputFile = tempDir.resolve("output.txt");
        Files.writeString(inputFile, "12,not-an-integer,120");

        NetworkAPIImplementation networkAPI = new NetworkAPIImplementation(
            new ProcessAPIImplementation(), new ConceptualAPIImplementation());

    JobResponse response = networkAPI.submitJob(jobRequest(inputFile, outputFile));

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertTrue(response.getJobStatus().contains("Job execution failed"));
    }

    /**
     * An out-of-range value makes the Conceptual API return its failure
     * Solution instead of propagating an exception. The Network API should
     * convert that failure into a failed JobResponse as well.
     */
    @Test
     public void conceptualApiFailureBecomesFailureResponse() throws Exception {
        Path inputFile = tempDir.resolve("invalid-perimeter.txt");
        Path outputFile = tempDir.resolve("output.txt");
        Files.writeString(inputFile, "0");

        NetworkAPIImplementation networkAPI = new NetworkAPIImplementation(new ProcessAPIImplementation(), new ConceptualAPIImplementation());

        JobResponse response = networkAPI.submitJob(jobRequest(inputFile, outputFile));

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertTrue(response.getJobStatus().contains("Validation error"));
    }


     private JobRequest jobRequest(Path inputFile, Path outputFile) {
        return new JobRequest() {
            @Override
            public String getJobId() {
                return "checkpoint5-integration-test";
            }

            @Override
            public String getJobDescription() {
                return "Exercise API error handling";
            }

            @Override
            public InputConfig getInputConfig() {
                return getInputConfig();

            }

            @Override
            public OutputConfig getOutputConfig() {
                return getOutputConfig ();
            }

            @Override
            public char getDelimiter() {
                return ',';
            }

            @Override
            public String getInputFilePath() {
                return inputFile.toString();
            }

            @Override
            public String getOutputFilePath() {
                return outputFile.toString();
            }

            @Override
            public Object getComputationType() {
                return "right-triangle-perimeter";
            }
        };
     }


    

}
