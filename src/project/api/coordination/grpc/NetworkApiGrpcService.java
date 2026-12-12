package project.api.coordination.grpc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import configurations.FileInputConfig;
import configurations.FileOutputConfig;
import io.grpc.stub.StreamObserver;
import project.api.coordination.JobRequestImp;
import project.api.coordination.UserCompEngAPI;
import project.api.coordination.jobhandler.JobResponse;
import project.api.coordination.user.JobRequest;

public class NetworkApiGrpcService extends NetworkComputeServiceGrpc.NetworkComputeServiceImplBase {

    private final UserCompEngAPI coordinator;

    public NetworkApiGrpcService(UserCompEngAPI coordinator) {
        if (coordinator == null) {
            throw new IllegalArgumentException("UserCompEngAPI coordinator cannot be null.");
        }
        this.coordinator = coordinator;
    }

    @Override
    public void submitJob(GrpcJobRequest request, StreamObserver<GrpcJobResponse> responseObserver) {
        String jobId = (request.getJobId() != null && !request.getJobId().isBlank())
                ? request.getJobId()
                : UUID.randomUUID().toString();
        Path tempInputFile = null;

        try {
            if (request.getOutputFilePath() == null || request.getOutputFilePath().isBlank()) {
                sendFailure(responseObserver, jobId, "Validation error: Output file path is required.");
                return;
            }

            char delimiter = (request.getDelimiter() != null && !request.getDelimiter().isEmpty())
                    ? request.getDelimiter().charAt(0)
                    : ';';

            String resolvedInputPath;
            if (request.hasTypedInputs()) {
                List<Integer> numbers = request.getTypedInputs().getNumbersList();
                if (numbers.isEmpty()) {
                    sendFailure(responseObserver, jobId, "Validation error: Typed number list cannot be empty.");
                    return;
                }
                tempInputFile = Files.createTempFile("grpc_typed_input_" + jobId + "_", ".txt");
                String content = numbers.stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));
                Files.writeString(tempInputFile, content);
                resolvedInputPath = tempInputFile.toAbsolutePath().toString();
            } else if (request.hasInputFilePath() && !request.getInputFilePath().isBlank()) {
                resolvedInputPath = request.getInputFilePath();
            } else {
                sendFailure(responseObserver, jobId, "Validation error: Provide an input file path or a list of numbers.");
                return;
            }

            String description = (request.getJobDescription() != null && !request.getJobDescription().isBlank())
                    ? request.getJobDescription()
                    : "gRPC Computation Request";

            JobRequest domainRequest = new JobRequestImp(
                    jobId,
                    description,
                    new FileInputConfig(resolvedInputPath),
                    new FileOutputConfig(request.getOutputFilePath(), String.valueOf(delimiter)),
                    delimiter
            );

            JobResponse domainResponse = coordinator.submitJob(domainRequest);

            GrpcJobResponse grpcResponse = GrpcJobResponse.newBuilder()
                    .setSuccess(domainResponse.isSuccess())
                    .setJobStatus(domainResponse.isSuccess() ? "SUCCESS" : "FAILURE")
                    .setJobId(jobId)
                    .setJobResult(domainResponse.getJobResult() != null ? domainResponse.getJobResult() : "")
                    .setMessage(domainResponse.getMessage() != null ? domainResponse.getMessage() : "")
                    .build();

            responseObserver.onNext(grpcResponse);
            responseObserver.onCompleted();
        } catch (IllegalArgumentException | IllegalStateException e) {
            sendFailure(responseObserver, jobId, "Validation error: " + e.getMessage());
        } catch (Exception e) {
            sendFailure(responseObserver, jobId, "Job execution failed: " + e.getMessage());
        } finally {
            if (tempInputFile != null) {
                try {
                    Files.deleteIfExists(tempInputFile);
                } catch (IOException ignored) {
                    // Best-effort cleanup
                }
            }
        }
    }

    private void sendFailure(StreamObserver<GrpcJobResponse> responseObserver, String jobId, String errorMessage) {
        GrpcJobResponse failure = GrpcJobResponse.newBuilder()
                .setSuccess(false)
                .setJobStatus("FAILURE")
                .setJobId(jobId)
                .setJobResult("")
                .setMessage(errorMessage)
                .build();
        responseObserver.onNext(failure);
        responseObserver.onCompleted();
    }
}