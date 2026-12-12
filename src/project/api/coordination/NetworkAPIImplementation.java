package project.api.coordination;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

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

    public static final int upperBound = 4; //for multi threading

    private final UserCompEngAPI networkAPI;
    private final CompEngDatastoreAPI processAPI;
    private final JobHandleCalcAPI conceptualAPI;

    private final Map<UUID, JobRequest> validatedJobs = new ConcurrentHashMap<>();

    private final ExecutorService executorService;

    public NetworkAPIImplementation(UserCompEngAPI networkAPI) {
        if (networkAPI == null) {
            throw new IllegalArgumentException("Delegate UserCompEngAPI cannot be null.");
        }
        this.networkAPI = networkAPI;
        this.processAPI = null;
        this.conceptualAPI = null;

        //
        this.executorService = Executors.newFixedThreadPool(upperBound);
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

        this.executorService = Executors.newFixedThreadPool(upperBound);
    }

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

    @Override
    public JobResponse submitJob(JobRequest job) {
        if (networkAPI != null) {
            if (job == null) {
                throw new IllegalArgumentException("Job request cannot be null.");
            }
            return networkAPI.submitJob(job);
        }
        return submitJobErrorHandle(job);
    }

    private JobResponse submitJobErrorHandle(JobRequest job) {
        try {
            UUID stepOneKey = doSubmitJob(job);
            if (processAPI == null || conceptualAPI == null) {
                throw new IllegalStateException("ProcessAPI and ConceptualAPI must be initialized.");
            }

            JobRequest validatedJob = validatedJobs.remove(stepOneKey);
            if (validatedJob == null) {
                throw new IllegalStateException("Invalid or already-consumed job validation key: " + stepOneKey);
            }

            InputConfig inputConfig = validatedJob.getInputConfig() != null
                    ? validatedJob.getInputConfig()
                    : new FileInputConfig(validatedJob.getInputFilePath());

            List<Integer> inputs = processAPI.read(inputConfig);
            if (inputs == null) {
                throw new IllegalStateException("ProcessAPI returned a null input list.");
            }

            List<Future<String>> callsInOrder = new ArrayList<>(inputs.size());
            for (Integer input : inputs) {
                if (input == null) {
                    throw new IllegalArgumentException("Can't have null integers.");
                }
                final int value = input;
                callsInOrder.add(executorService.submit(() -> computeSingleInput(value)));
            }

            List<String> computedResults = new ArrayList<>(inputs.size());
            for (Future<String> future : callsInOrder) {
                try {
                    String result = future.get();
                    if (result != null) {
                        computedResults.add(result);
                    }
                } catch (java.util.concurrent.ExecutionException e) {
                    Throwable cause = e.getCause();
                    if (cause instanceof RuntimeException runtimeException) {
                        throw runtimeException;
                    }
                    throw new IllegalStateException(cause != null ? cause.getMessage() : e.getMessage(), cause);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Computation interrupted.", e);
                }
            }

            OutputConfig outputConfig = validatedJob.getOutputConfig() != null
                    ? validatedJob.getOutputConfig()
                    : new FileOutputConfig(validatedJob.getOutputFilePath());

            List<String> writtenResults = processAPI.write(outputConfig, computedResults);
            
            if (writtenResults == null || writtenResults.size() != computedResults.size()) {
                throw new IllegalStateException("ProcessAPI failed to write the computed results.");
            }



            

            return buildJobResponse(true, "Job completed successfully.");
        } catch (NumberFormatException e) {
            return buildJobResponse(false, "Job execution failed: " + e.getMessage());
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
                return "";
            }

            @Override
            public String getJobResult() {
                return "";
            }

            @Override
            public String getMessage() {
                return message;
            }
        };
    }

    private String computeSingleInput(int input) {
        Solution solution = conceptualAPI.computeResult(buildComputation(input));
        if (solution == null || "FAILURE".equalsIgnoreCase(solution.getStatus())) {
            String errorMsg = solution != null ? solution.getMessage() : "ConceptualAPI returned null solution.";
            throw new IllegalStateException(errorMsg);
        }

        List<Integer> output = solution.getOutput();
        if (output != null && !output.isEmpty()) {
            return String.valueOf(output.get(0));
        }
        return null;
    }

    public void shutdown() {
        executorService.shutdown();
    }
}
