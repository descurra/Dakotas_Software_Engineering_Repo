import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import project.api.computation.ConceptualAPIImplementation;
import project.api.computation.jobhandler.Computation;
import project.api.computation.calculate.Solution;
import project.checkpointtests.InMemoryInputConfig;
import project.checkpointtests.InMemoryOutputConfig;

public class ComputeEngineIntegrationTest {

    @Test
    public void testComputeEngine() {
        // Test input data
        List<Integer> inputValues = Arrays.asList(1, 10, 25);

        InMemoryInputConfig inputConfig = new InMemoryInputConfig(inputValues);
        InMemoryOutputConfig outputConfig = new InMemoryOutputConfig();

        // Use the test-only datastore implementation for the Process API.
        InMemoryDataStore processAPI = new InMemoryDataStore();
        List<Integer> readData = processAPI.read(inputConfig);

        // Use the real Conceptual API implementation to compute results.
        ConceptualAPIImplementation conceptualAPI = new ConceptualAPIImplementation();
        List<Integer> computedResults = conceptualAPI.process(readData);

        // Convert the integer results to strings and write them through the
        // test Process API, just as the compute pipeline should do.
        List<String> stringResults = computedResults.stream()
            .map(String::valueOf)
            .toList();
        List<String> writtenOutput = processAPI.write(outputConfig, stringResults);

        Assertions.assertEquals(List.of("0", "0", "0"), writtenOutput);
        Assertions.assertEquals(writtenOutput, outputConfig.getDataOutput());
    }

    @Test
    public void testConceptualApiWithComputationRequest() {
        ConceptualAPIImplementation conceptualAPI = new ConceptualAPIImplementation();

        Computation computation = new Computation() {
            @Override
            public int getExpression() {
                return 12;
            }

            @Override
            public Object getInput() {
                return null;
            }
        };

        Solution solution = conceptualAPI.computeResult(computation);

        Assertions.assertEquals("SUCCESS", solution.getStatus());
        Assertions.assertEquals(List.of(1), solution.getOutput());
    }
}
