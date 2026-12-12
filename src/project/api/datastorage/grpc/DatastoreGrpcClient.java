package project.api.datastorage.grpc;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import configurations.FileInputConfig;
import configurations.FileOutputConfig;
import configurations.InputConfig;
import configurations.OutputConfig;
import io.grpc.Grpc;
import io.grpc.InsecureChannelCredentials;
import io.grpc.ManagedChannel;
import io.grpc.StatusRuntimeException;
import project.api.datastorage.CompEngDatastoreAPI;
import project.api.datastorage.datastore.WriteResponse;
import project.api.datastorage.jobhandler.Data;
import project.api.datastorage.jobhandler.Location;

public class DatastoreGrpcClient implements CompEngDatastoreAPI {

    private final ManagedChannel channel;
    private final DatastoreServiceGrpc.DatastoreServiceBlockingStub blockingStub;

    public DatastoreGrpcClient(String host, int port) {
        this.channel = Grpc.newChannelBuilderForAddress(host, port, InsecureChannelCredentials.create())
                .build();
        this.blockingStub = DatastoreServiceGrpc.newBlockingStub(channel);
    }

    public void shutdown() throws InterruptedException {
        channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
    }

    @Override
    public List<Integer> read(InputConfig inputConfig) {
        if (inputConfig == null) {
            throw new IllegalArgumentException("InputConfig cannot be null.");
        }

        String filePath = extractInputPath(inputConfig);
        try {
            ReadResponse response = blockingStub.read(
                    ReadRequest.newBuilder()
                            .setFilePath(filePath)
                            .build()
            );

            if (!response.getSuccess()) {
                throw new IllegalStateException(response.getErrorMessage());
            }
            return new ArrayList<>(response.getNumbersList());
        } catch (StatusRuntimeException e) {
            throw new IllegalStateException("Datastore gRPC read failed: " + e.getStatus().getDescription(), e);
        }
    }

    @Override
    public List<String> write(OutputConfig outputConfig, List<String> data) {
        if (outputConfig == null || data == null) {
            throw new IllegalArgumentException("OutputConfig and data cannot be null.");
        }

        String filePath = extractOutputPath(outputConfig);
        String delimiter = extractDelimiter(outputConfig);

        try {
            project.api.datastorage.grpc.WriteResponse response = blockingStub.write(
                    WriteRequest.newBuilder()
                            .setFilePath(filePath)
                            .setDelimiter(delimiter)
                            .addAllResults(data)
                            .build()
            );

            if (!response.getSuccess()) {
                throw new IllegalStateException(response.getErrorMessage());
            }
            return new ArrayList<>(response.getWrittenResultsList());
        } catch (StatusRuntimeException e) {
            throw new IllegalStateException("Datastore gRPC write failed: " + e.getStatus().getDescription(), e);
        }
    }

    @Override
    public List<Integer> readData(Location read) {
        throw new UnsupportedOperationException("readData(Location) is not supported over gRPC; use read(InputConfig).");
    }

    @Override
    public WriteResponse writeData(Data write) {
        throw new UnsupportedOperationException("writeData(Data) is not supported over gRPC; use write(OutputConfig, List<String>).");
    }

    private String extractInputPath(InputConfig config) {
        if (config instanceof FileInputConfig fileConfig) {
            return fileConfig.getFilePath();
        }
        throw new IllegalArgumentException("Unsupported InputConfig for remote datastore: " + config.getClass().getName());
    }

    private String extractOutputPath(OutputConfig config) {
        if (config instanceof FileOutputConfig fileConfig) {
            return fileConfig.getFilePath();
        }
        throw new IllegalArgumentException("Unsupported OutputConfig for remote datastore: " + config.getClass().getName());
    }

    private String extractDelimiter(OutputConfig config) {
        if (config instanceof FileOutputConfig fileConfig && fileConfig.getDelimiter() != null) {
            return String.valueOf(fileConfig.getDelimiter());
        }
        return ";";
    }
}