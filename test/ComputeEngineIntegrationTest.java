import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import project.api.computation.ConceptualAPIImplementation;
import project.api.coordination.NetworkAPIImplementation;
import project.api.coordination.jobhandler.JobResponse;
import project.api.coordination.user.JobRequest;
import project.api.datastorage.CompEngDatastoreAPI;

public class ComputeEngineIntegrationTest {

    @TempDir
    Path tempDir;

    @Test
    public void testComputeEngineUsesRealNetworkAndConceptualApis() throws Exception {
        // NetworkAPIImplementation requires file paths in the job request. The
        // test-only InMemoryDataStore still acts as the Process API, and reads
        // these values through the FileInputConfig supplied by the network API.
        Path inputFile = tempDir.resolve("input.txt");
        Path outputFile = tempDir.resolve("output.txt");
        Files.writeString(inputFile, "1,10,25");

        CompEngDatastoreAPI processAPI = new InMemoryDataStore();
        ConceptualAPIImplementation conceptualAPI = new ConceptualAPIImplementation();
        NetworkAPIImplementation networkAPI = new NetworkAPIImplementation(processAPI, conceptualAPI);

        JobResponse response = networkAPI.submitJob(jobRequest(inputFile, outputFile));

        Assertions.assertNotNull(response);
        Assertions.assertTrue(response.isSuccess(), response.getJobStatus());
        Assertions.assertEquals("Job completed successfully.", response.getJobStatus());
    }

    private JobRequest jobRequest(Path inputFile, Path outputFile) {
        return new JobRequest() {
            @Override
            public String getJobId() {
                return "compute-engine-integration";
            }

            @Override
            public String getJobDescription() {
                return "Integration test job";
            }

            @Override
            public configurations.InputConfig getInputConfig() {
                return null;
            }

            @Override
            public configurations.OutputConfig getOutputConfig() {
                return null;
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
