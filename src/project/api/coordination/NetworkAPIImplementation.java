package project.api.coordination;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import configurations.FileInputConfig;
import configurations.FileOutputConfig;
import configurations.InputConfig;
import configurations.OutputConfig;
import project.api.computation.JobHandleCalcAPI;
import project.api.computation.calculate.Solution;
import project.api.computation.jobhandler.Computation;
import project.api.coordination.jobhandler.JobResponse;
import project.api.coordination.user.JobRequest;
import project.api.datastorage.CompEngDatastoreAPI;

public class NetworkAPIImplementation implements UserCompEngAPI {

    private final UserCompEngAPI networkAPI;
    private final CompEngDatastoreAPI processAPI;
    private final JobHandleCalcAPI conceptualAPI;
    private final Map<UUID, JobRequest> validatedJobs = new HashMap<>();

    // Receive request to start computation and return result status
    public NetworkAPIImplementation(UserCompEngAPI networkAPI) {
        if (networkAPI == null) {
            throw new IllegalArgumentException("Delegate UserCompEngAPI cannot be null.");
        }
        this.networkAPI = networkAPI;
        this.processAPI = null;
        this.conceptualAPI = null;
    }

    public NetworkAPIImplementation(CompEngDatastoreAPI processAPI, JobHandleCalcAPI conceptualAPI) {
        if (processAPI == null) {
            throw new IllegalArgumentException("CompEngDatastoreAPI (processAPI) cannot be null.");
        }
        if (conceptualAPI == null) {
            throw new IllegalArgumentException("JobHandleCalcAPI (conceptualAPI) cannot be null.");
        }
        this.networkAPI = null;
        this.processAPI = processAPI;
        this.conceptualAPI = conceptualAPI;
    }

    // Step 1: Validate JobRequest and store intermediate validated state keyed by UUID
    public UUID doSubmitJob(JobRequest job) {
        if (job == null) {
            throw new IllegalArgumentException("Job request cannot be null.");
        }
        if (job.getInputFilePath() == null || job.getInputFilePath().isBlank()) {
            throw new IllegalArgumentException("Input file path cannot be null or empty.");
        }
        if (job.getOutputFilePath() == null || job.getOutputFilePath().isBlank()) {
            throw new IllegalArgumentException("Output file path cannot be null or empty.");
        }
        if (job.getInputFilePath().trim().equals(job.getOutputFilePath().trim())) {
            throw new IllegalArgumentException("Input and output file paths must be different.");
        }
        if (job.getComputationType() == null) {
            throw new IllegalArgumentException("Computation type cannot be null.");
        }

        File inputFile = new File(job.getInputFilePath());
        if (!inputFile.exists() || !inputFile.isFile() || !inputFile.canRead()) {
            throw new IllegalArgumentException("Input file does not exist or is not readable: " + job.getInputFilePath());
        }

        UUID key = UUID.randomUUID();
        validatedJobs.put(key, job);
        return key;
    }

    // Step 2: Entry point delegating to error-handled pipeline
    @Override
    public JobResponse submitJob(JobRequest job) {
        if (networkAPI != null) {
            doSubmitJob(job);
            return networkAPI.submitJob(job);
        }
        return submitJobErrorHandle(job);
    }

    // Exception handling with try-catch blocks for submitJob method
    private JobResponse submitJobErrorHandle(JobRequest job) {
        try {
            // 1. Validate request and dependencies
            UUID stepOneKey = doSubmitJob(job);
            if (processAPI == null || conceptualAPI == null) {
                throw new IllegalStateException("ProcessAPI and ConceptualAPI must be initialized.");
            }

            // Consume validated JobRequest using remove() to prevent unbounded map growth
            JobRequest validatedJob = validatedJobs.remove(stepOneKey);
            if (validatedJob == null) {
                throw new IllegalStateException("Invalid or already-consumed job validation key: " + stepOneKey);
            }

            // 2. Read inputs via ProcessAPI
            InputConfig inputConfig = new FileInputConfig(validatedJob.getInputFilePath());
            List<Integer> inputs = processAPI.read(inputConfig);
            if (inputs == null) {
                throw new IllegalStateException("ProcessAPI returned a null input list.");
            }

            // 3. Compute results via ConceptualAPI for each integer input
            List<String> computedResults = new ArrayList<>(inputs.size());
            for (Integer input : inputs) {
                if (input == null) {
                    throw new IllegalArgumentException("Input file cannot contain null integers.");
                }

                Computation computation = buildComputation(input);
                Solution solution = conceptualAPI.computeResult(computation);

                if (solution == null || "FAILURE".equalsIgnoreCase(solution.getStatus())) {
                    String errorMsg = (solution != null) ? solution.getMessage() : "ConceptualAPI returned null solution.";
                    throw new IllegalStateException(errorMsg);
                }

                List<Integer> output = solution.getOutput();
                if (output != null && !output.isEmpty()) {
                    computedResults.add(String.valueOf(output.get(0)));
                }
            }

            // 4. Write delimited output via ProcessAPI
            

            return buildJobResponse(true, "Job completed successfully.");

        } catch (IllegalArgumentException | IllegalStateException e) {
            return buildJobResponse(false, "Validation error: " + e.getMessage());
        } catch (Exception e) {
            return buildJobResponse(false, "Job execution failed: " + e.getMessage());
        }
    }

    private Computation buildComputation(int perimeter) {
        return new Computation() {
            @Override
            public int getExpression() {
                return perimeter;
            }

            @Override
            public Object getInput() {
                throw new UnsupportedOperationException("Unimplemented method 'getInput'");
            }
        };
    }

    private JobResponse buildJobResponse(boolean success, String message) {
        return new JobResponse() {
            @Override
            public boolean isSuccess() {
                return success;
            }

            @Override
            public String getJobStatus() {
                return message;
            }

            @Override
            public String getJobId() {
                // TODO Auto-generated method stub
                throw new UnsupportedOperationException("Unimplemented method 'getJobId'");
            }


            @Override
            public String getJobResult() {
                // TODO Auto-generated method stub
                throw new UnsupportedOperationException("Unimplemented method 'getJobResult'");
            }

            @Override
            public String getMessage() {
                // TODO Auto-generated method stub
                throw new UnsupportedOperationException("Unimplemented method 'getMessage'");
            }
        };
    }
}