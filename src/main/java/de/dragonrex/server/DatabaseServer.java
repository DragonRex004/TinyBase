package de.dragonrex.server;

import de.dragonrex.config.StorageConfig;
import de.dragonrex.config.StorageService;
import de.dragonrex.database.DataRequest;
import de.dragonrex.database.Database;
import de.dragonrex.storage.SingleFileStorage;
import de.dragonrex.util.JwtUtil;
import io.javalin.Javalin;

import java.util.Map;

public class DatabaseServer {
    private Javalin webserver;
    private int port;
    private StorageService storageService;

    public DatabaseServer(int port) {
        this.port = port;
        this.storageService = new StorageService();
        this.webserver = Javalin.create(config -> {
            config.showJavalinBanner = false;
        });
        this.registerRoutes();
    }

    public void start() {
        this.webserver.start(port);
    }

    private void registerRoutes() {

        this.webserver.post("api/v1/auth/login", ctx -> {
            LoginRequest req = ctx.bodyAsClass(LoginRequest.class);

            if(!req.password.equals("admin") || !req.username.equals("admin")) {
                ctx.status(401).json(error("Invalid username or password"));
                return;
            }

            String userId = "user-123";

            String token = JwtUtil.createTokenForUser(userId);

            ctx.json(Map.of(
                    "success", true,
                    "token", token
            ));
        });

        this.webserver.before("/api/v1/data/*", ctx -> {
           String auth = ctx.header("Authorization");

           if(auth == null || !auth.startsWith("Bearer ")) {
               ctx.status(401).json("Missing token");
               return;
           }

           String token = auth.substring(7);

           String userId = JwtUtil.verifyAndExtractUserId(token);
           if(userId == null) {
               ctx.status(401).json("Invalid token");
               return;
           }

           ctx.attribute("userId", userId);
        });

        this.webserver.get("api/v1/data", ctx -> {
           String userId = ctx.attribute("userId");

            SingleFileStorage<Database> storage = this.storageService.forUser(userId);

            Database db = storage.load();
            if (db == null) db = new Database();
            ctx.json(ok(db));
        });

        this.webserver.post("api/v1/data", ctx -> {
           String userId = ctx.attribute("userId");

           SingleFileStorage<Database> storage = this.storageService.forUser(userId);
           Database db = storage.load();
           if (db == null) db = new Database();

           DataRequest req = ctx.bodyAsClass(DataRequest.class);
           db.put(req.key, req.value);
           storage.save(db);
           ctx.status(201).json(ok());
        });

        this.webserver.get("api/v1/data/{key}", ctx -> {
            String userId = ctx.attribute("userId");
            String key = ctx.pathParam("key");

            SingleFileStorage<Database> storage = this.storageService.forUser(userId);

            Database db = storage.load();
            String value = db.values.get(key);

            if(value == null) {
                ctx.status(404).json(error("Key not found"));
                return;
            }

            ctx.json(ok(value));
        });
    }

    public void stop() {
        webserver.stop();
    }

    static Object ok() {
        return Map.of("success", true);
    }

    static Object ok(Object data) {
        return Map.of("success", true, "data", data);
    }

    static Object error(String msg) {
        return Map.of("success", false, "error", msg);
    }
}
