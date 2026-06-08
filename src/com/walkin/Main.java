package com.walkin;

import com.sun.net.httpserver.HttpServer;
import com.walkin.handler.*;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) throws Exception {
        int port = 8080;
        if (args.length > 0) {
            try { port = Integer.parseInt(args[0]); } catch (Exception ignored) {}
        }

        DataStore      store    = new DataStore();
        SessionManager sessions = new SessionManager();

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/auth",  new AuthHandler(store, sessions));
        server.createContext("/api/jobs",  new JobHandler(store, sessions));
        server.createContext("/api/admin", new AdminHandler(store, sessions));
        server.createContext("/",          new StaticHandler());
        server.setExecutor(Executors.newFixedThreadPool(10));
        server.start();

        System.out.println();
        System.out.println("  ==========================================");
        System.out.println("        WalkIn.IN  is  running!");
        System.out.println("  ==========================================");
        System.out.println("  Open browser: http://localhost:" + port);
        System.out.println();
        System.out.println("  Demo User  : arjun@demo.com");
        System.out.println("  Password   : demo123");
        System.out.println();
        System.out.println("  Admin      : admin@walkin.in");
        System.out.println("  Password   : Admin@2024");
        System.out.println("  Secret Key : WALKIN2024");
        System.out.println();
        System.out.println("  Press Ctrl+C to stop");
        System.out.println("  ==========================================");
    }
}
