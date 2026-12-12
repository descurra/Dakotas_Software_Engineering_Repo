package project.api.coordination.grpc;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import io.grpc.Grpc;
import io.grpc.InsecureChannelCredentials;
import io.grpc.ManagedChannel;
import io.grpc.StatusRuntimeException;

public class CoordinationGrpcClient { 
    private final ManagedChannel channel;
    private final NetworkComputeServiceGrpc.NetworkComputeServiceBlockingStub blockingStub;

    public CoordinationGrpcClient(String host, int port) {
        this.channel = Grpc.newChannelBuilderForAddress(host, port, InsecureChannelCredentials.create()).build();
        this.blockingStub = NetworkComputeServiceGrpc.newBlockingStub(channel);
    }

    public void shutdown() throws InterruptedException {
        channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
    }

    public GrpcJobResponse submitFileJob(String inputPath, String outputPath, String delimiter) {
        GrpcJobRequest.Builder builder = GrpcJobRequest.newBuilder().setJobId(UUID.randomUUID().toString()).setJobDescription("CLI File Computation Job").setComputationType("RIGHT_TRIANGLE_PERIMETER").setInputFilePath(inputPath).setOutputFilePath(outputPath);

        if (delimiter != null && !delimiter.isEmpty()) {
            builder.setDelimiter(delimiter);
        }

        return blockingStub.submitJob(builder.build());
    }

    public GrpcJobResponse submitTypedListJob(List<Integer> numbers, String outputPath, String delimiter) {
        TypedInputList typedList = TypedInputList.newBuilder().addAllNumbers(numbers).build();

        GrpcJobRequest.Builder builder = GrpcJobRequest.newBuilder().setJobId(UUID.randomUUID().toString()).setJobDescription("CLI Typed-List Computation Job").setComputationType("RIGHT_TRIANGLE_PERIMETER").setTypedInputs(typedList).setOutputFilePath(outputPath);

        if (delimiter != null && !delimiter.isEmpty()) {
            builder.setDelimiter(delimiter);
        }

        return blockingStub.submitJob(builder.build());
    }

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 50051;

        CoordinationGrpcClient client = new CoordinationGrpcClient(host, port);

        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("=== Compute Engine Client ===");
            System.out.println("Select input type:");
            System.out.println("  1) Input file path");
            System.out.println("  2) Typed list of numbers");
            System.out.print("Enter 1 or 2: ");
            String choice = scanner.nextLine().trim();

            boolean useTypedList = "2".equals(choice);
            String inputFilePath = null;
            List<Integer> typedNumbers = new ArrayList<>();

            if (useTypedList) {
                System.out.print("Enter numbers separated by commas or spaces (e.g., 12, 24, 60): ");
                String rawNumbers = scanner.nextLine().trim();
                for (String token : rawNumbers.split("[,\\s]+")) {
                    if (!token.isEmpty()) {
                        try {
                            typedNumbers.add(Integer.parseInt(token));
                        } catch (NumberFormatException e) {
                            System.err.println("Task Failed: '" + token + "' is not a valid integer.");
                            return;
                        }
                    }
                }
                if (typedNumbers.isEmpty()) {
                    System.err.println("Task Failed: No numbers were entered.");
                    return;
                }
            } else if ("1".equals(choice)) {
                System.out.print("Enter input file path: ");
                inputFilePath = scanner.nextLine().trim();
                if (inputFilePath.isEmpty()) {
                    System.err.println("Task Failed: Input file path cannot be empty.");
                    return;
                }
            } else {
                System.err.println("Task Failed: Invalid option '" + choice + "'. Enter 1 or 2.");
                return;
            }

            System.out.print("Enter output file path: ");
            String outputFilePath = scanner.nextLine().trim();
            if (outputFilePath.isEmpty()) {
                System.err.println("Task Failed: Output file path cannot be empty.");
                return;
            }

            System.out.print("Enter output delimiter (optional, press Enter for default ';'): ");
            String delimiterInput = scanner.nextLine();
            String delimiter = delimiterInput.isEmpty() ? ";" : delimiterInput;

            System.out.println("\nSending job to server (" + host + ":" + port + ")...");

            GrpcJobResponse response = useTypedList? client.submitTypedListJob(typedNumbers, outputFilePath, delimiter) : client.submitFileJob(inputFilePath, outputFilePath, delimiter);

            System.out.println("\n=== Task Complete ===");
            if (response.getSuccess()) {
                System.out.println("Outcome : SUCCEEDED");
                System.out.println("Job ID  : " + response.getJobId());
                if (!response.getJobResult().isEmpty()) {
                    System.out.println("Result  : " + response.getJobResult());
                }
                System.out.println("Message : " + response.getMessage());
                System.out.println("Output  : Written to " + outputFilePath);
            } else {
                System.out.println("Outcome : FAILED");
                System.out.println("Job ID  : " + response.getJobId());
                System.out.println("Reason  : " + response.getMessage());
            }
        } catch (StatusRuntimeException e) {
            System.err.println("\n=== Task Complete ===");
            System.err.println("Outcome : FAILED (gRPC Error: " + e.getStatus().getCode() + ")");
            System.err.println("Reason  : " + e.getStatus().getDescription());
        } finally {
            try {
                client.shutdown();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}