package tn.iset.covoiturage.web;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import tn.iset.covoiturage.grpc.*;

/** Cree le canal gRPC une seule fois au demarrage de l'application et le ferme a l'arret. */
@WebListener
public class GrpcClients implements ServletContextListener {
    private static ManagedChannel channel;
    private static TrajetServiceGrpc.TrajetServiceBlockingStub trajets;
    private static ReservationServiceGrpc.ReservationServiceBlockingStub reservations;
    private static NotationServiceGrpc.NotationServiceBlockingStub notations;

    @Override
    public void contextInitialized(ServletContextEvent e) {
        String host = System.getProperty("grpc.host", "localhost");
        int port = Integer.getInteger("grpc.port", 50051);
        channel = ManagedChannelBuilder.forAddress(host, port).usePlaintext().build();
        trajets = TrajetServiceGrpc.newBlockingStub(channel);
        reservations = ReservationServiceGrpc.newBlockingStub(channel);
        notations = NotationServiceGrpc.newBlockingStub(channel);
    }

    @Override
    public void contextDestroyed(ServletContextEvent e) {
        if (channel != null) channel.shutdown();
    }

    public static TrajetServiceGrpc.TrajetServiceBlockingStub trajets() { return trajets; }
    public static ReservationServiceGrpc.ReservationServiceBlockingStub reservations() { return reservations; }
    public static NotationServiceGrpc.NotationServiceBlockingStub notations() { return notations; }
}
