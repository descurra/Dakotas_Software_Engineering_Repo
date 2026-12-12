package project.api.computation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import project.api.computation.calculate.Solution;
import project.api.computation.jobhandler.Computation;

public class ConceptualAPIImplementation implements JobHandleCalcAPI {

    private static final int MIN_PERIMETER = 1;
    private static final int MAX_PERIMETER = 10000;

    private final JobHandleCalcAPI conceptualAPI;
    private final Map<UUID, Integer> intermediateComputations = new ConcurrentHashMap<>();

    public ConceptualAPIImplementation(JobHandleCalcAPI conceptualAPI) {
        if (conceptualAPI == null) {
            throw new IllegalArgumentException("Delegate JobHandleCalcAPI cannot be null.");
        }
        this.conceptualAPI = conceptualAPI;
    }

    public ConceptualAPIImplementation() {
        this.conceptualAPI = this;
    }

    public static int calculateRightTriangleSolutions(int p) {
        if (p < MIN_PERIMETER || p > MAX_PERIMETER) {
            throw new IllegalArgumentException(
                "Perimeter must be between " + MIN_PERIMETER + " and " + MAX_PERIMETER + ", got: " + p
            );
        }

        int solCount = 0;
        for (int a = 1; a < p / 2; a++) {
            for (int b = a; b <= (p - a) / 2; b++) {
                int c = p - a - b;
                if (a * a + b * b == c * c) {
                    solCount++;
                }
            }
        }
        return solCount;
    }

    public List<Integer> process(List<Integer> readData) {
        if (readData == null) {
            throw new IllegalArgumentException("Input perimeter list cannot be null.");
        }
        if (readData.isEmpty()) {
            return Collections.emptyList();
        }

        List<Integer> results = new ArrayList<>(readData.size());
        for (Integer perimeter : readData) {
            if (perimeter == null) {
                throw new IllegalArgumentException("Perimeter list cannot contain null elements.");
            }
            results.add(calculateRightTriangleSolutions(perimeter));
        }
        return results;
    }

    // Step 1: Validate single int perimeter from Computation and store in Map keyed by UUID
    public UUID doComputeResult(Computation cal) {
        if (cal == null) {
            throw new IllegalArgumentException("Computation request cannot be null.");
        }

        int p = cal.getExpression();
        if (p < MIN_PERIMETER || p > MAX_PERIMETER) {
            throw new IllegalArgumentException(
                "Perimeter out of valid range [" + MIN_PERIMETER + ", " + MAX_PERIMETER + "]: " + p
            );
        }

        UUID key = UUID.randomUUID();
        intermediateComputations.put(key, p);
        return key;
    }

    // Step 2: Consume and validate intermediate state before computing
    public Solution finalizeComputeResult(UUID stepOneKey) {
        if (stepOneKey == null) {
            throw new IllegalArgumentException("Computation step key cannot be null.");
        }

        // Using remove() instead of get() prevents the Map from growing infinitely
        Integer validatedPerimeter = intermediateComputations.remove(stepOneKey);
        if (validatedPerimeter == null) {
            throw new IllegalStateException("Invalid or already-consumed computation key: " + stepOneKey);
        }

        int solutionCount = calculateRightTriangleSolutions(validatedPerimeter);
        return buildSolution(List.of(solutionCount), "Computation completed successfully.", "SUCCESS");
    }

    @Override
    public Solution computeResult(Computation cal) {
        if (conceptualAPI != this) {
            return conceptualAPI.computeResult(cal);
        }

        try {
            UUID stepOneKey = doComputeResult(cal);
            return finalizeComputeResult(stepOneKey);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return buildSolution(Collections.emptyList(), "Validation error: " + e.getMessage(), "FAILURE");
        } catch (Exception e) {
            return buildSolution(Collections.emptyList(), "Computation error: " + e.getMessage(), "FAILURE");
        }
    }

    private Solution buildSolution(List<Integer> output, String message, String status) {
        List<Integer> safeOutput = Collections.unmodifiableList(new ArrayList<>(output));
        return new Solution() {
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

            @Override
            public int getResult() {
                throw new UnsupportedOperationException("Unimplemented method 'getResult'");
            }
        };
    }
}