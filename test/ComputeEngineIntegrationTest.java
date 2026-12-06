import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import configurations.InputConfig;
import configurations.OutputConfig;
import project.api.computation.ConceptualAPIImplementation;
import project.api.coordination.NetworkAPIImplementation;
import project.api.coordination.jobhandler.JobResponse;
import project.api.coordination.user.JobRequest;
import project.api.datastorage.CompEngDatastoreAPI;
import project.checkpointtests.InMemoryOutputConfig;

public class ComputeEngineIntegrationTest {

    @TempDir
    Path tempDir;

    @Test
    public void testComputeEngineUsesRealApisAndStoresResults() throws Exception {
        List<Integer> inputValues = List.of(1, 10, 25);
        Path inputFile = tempDir.resolve("input.txt");
        Path outputFile = tempDir.resolve("output.txt");
        Files.writeString(inputFile, "1,10,25");

        InMemoryOutputConfig outputConfig = new InMemoryOutputConfig();
        CompEngDatastoreAPI processAPI = new InMemoryDataStore();
        ConceptualAPIImplementation conceptualAPI = new ConceptualAPIImplementation();
        NetworkAPIImplementation networkAPI = new NetworkAPIImplementation(processAPI, conceptualAPI);

        JobResponse response = networkAPI.submitJob(jobRequest(inputFile, outputFile, outputConfig));

        Assertions.assertNotNull(response);
        Assertions.assertTrue(response.isSuccess(), response.getJobStatus());
        Assertions.assertEquals("Job completed successfully.", response.getJobStatus());
        Assertions.assertEquals(List.of("0", "0", "0"), outputConfig.getDataOutput());
    }

    private JobRequest jobRequest(Path inputFile, Path outputFile, OutputConfig outputConfig) {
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
            public InputConfig getInputConfig() {
                return null;
            }

            @Override
            public OutputConfig getOutputConfig() {
                return outputConfig;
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
