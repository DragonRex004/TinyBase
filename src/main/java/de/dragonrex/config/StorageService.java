package de.dragonrex.config;

import de.dragonrex.database.Database;
import de.dragonrex.storage.SingleFileStorage;

import java.io.File;
import java.util.concurrent.ConcurrentHashMap;

public class StorageService {
    private final ConcurrentHashMap<String , SingleFileStorage<Database>> cache = new ConcurrentHashMap<>();

    public SingleFileStorage<Database> forUser(String userId) {
        return cache.computeIfAbsent(userId, id -> {
            StorageConfig cfg = configForUser(id);

            return new SingleFileStorage<>(
                    cfg.file(),
                    Database.class,
                    cfg.version(),
                    cfg.password()
            );
        });
    }

    private StorageConfig configForUser(String userId) {
        File file = new File("data/users/" + userId + ".kryo");

        int version = 1;
        String password = "secret-" + userId;

        return new StorageConfig(file, version, password);
    }
}
