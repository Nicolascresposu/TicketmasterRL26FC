package edu.upb.tickmaster;

import edu.upb.tickmaster.db.Database;
import edu.upb.tickmaster.db.DatabaseConfig;
import edu.upb.tickmaster.db.PurchaseRepository;
import edu.upb.tickmaster.grpc.ProtoServer;
import edu.upb.tickmaster.httpserver.ApacheServer;

import java.io.IOException;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws IOException, InterruptedException {
        Database database = new Database(DatabaseConfig.fromEnv());
        PurchaseRepository purchaseRepository = new PurchaseRepository(database);
        try {
            database.verifyConnection();
            purchaseRepository.ensureTableExists();
            System.out.println("-------- PostgreSQL connected: " + database.configSummary() + " ---------");
            System.out.println("-------- Table ready: purchases ---------");
        } catch (SQLException e) {
            throw new IllegalStateException("Could not connect to PostgreSQL. Set DB_HOST/DB_PORT/DB_NAME/DB_USER/DB_PASSWORD if needed.", e);
        }

        ApacheServer apacheServer = new ApacheServer();
        apacheServer.start();
        System.out.println("-------- TickMaster started 1.0 ---------");
        System.out.println("-------- Puerto:  1914 ---------");
        System.out.println("-------- Stereum Tech           ---------");

        ProtoServer protoServer = new ProtoServer(purchaseRepository);
        protoServer.start();
    }
}
