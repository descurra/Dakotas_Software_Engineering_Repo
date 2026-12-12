package project.api.coordination.grpc;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import io.grpc.Grpc;
import io.grpc.InsecureServerCredentials;
import io.grpc.Server;
import project.api.computation.ConceptualAPIImplementation;
import project.api.coordination.NetworkAPIImplementation;
import project.api.datastorage.grpc.DatastoreGrpcClient;

public class NetworkApiGrpcServer {

    private final int port;
    private final Server server;
    private final NetworkAPIImplementation coordinator;
    private final DatastoreGrpcClient datastoreClient;

    public NetworkApiGrpcServer(int port, String datastoreHost, int datastorePort) {
        this.port = port;
        this.datastoreClient = new DatastoreGrpcClient(datastoreHost, datastorePort);
        ConceptualAPIImplementation conceptualAPI = new ConceptualAPIImplementation();
        this.coordinator = new NetworkAPIImplementation(datastoreClient, conceptualAPI);

        this.server = Grpc.newServerBuilderForPort(port, InsecureServerCredentials.create())
                .addService(new NetworkApiGrpcService(coordinator))
                .build();
    }

    public void start() throws IOException {
        server.start();
        System.out.println("Compute Server (NetworkAPI) listening on port " + port);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                NetworkApiGrpcServer.this.stop();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }));
    }

    public void stop() throws InterruptedException {
        if (server != null) {
            server.shutdown().awaitTermination(30, TimeUnit.SECONDS);
        }
        coordinator.shutdown();
        datastoreClient.shutdown();
    }

    public void blockUntilShutdown() throws InterruptedException {
        if (server != null) {
            server.awaitTermination();
        }
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 50051;
        String datastoreHost = args.length > 1 ? args[1] : "localhost";
        int datastorePort = args.length > 2 ? Integer.parseInt(args[2]) : 50052;

        NetworkApiGrpcServer server = new NetworkApiGrpcServer(port, datastoreHost, datastorePort);
        server.start();
        server.blockUntilShutdown();
    }
}