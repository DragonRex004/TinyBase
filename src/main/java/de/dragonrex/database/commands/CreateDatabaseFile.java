package de.dragonrex.database.commands;

import de.dragonrex.commands.Command;
import de.dragonrex.database.Database;
import de.dragonrex.storage.SingleFileStorage;

import java.io.File;

public class CreateDatabaseFile implements Command {
    @Override
    public String name() {
        return "createDb";
    }

    @Override
    public String desc() {
        return "Creates a new database file";
    }

    @Override
    public void execute(String[] args) {
        Database db = new Database();
        db.put("user:1", "Max");
        db.put("user:2", "Anna");

        SingleFileStorage<Database> storage =
                new SingleFileStorage<>(
                        new File("secure/" + args[0] + ".kryo"),
                        Database.class,
                        Integer.parseInt(args[1]),
                        args[2]
                );

        storage.save(db);
        System.out.println("Saved database to file");

        System.out.println("Loading database from file...");
        Database loaded = storage.load();
        System.out.println(loaded);
        System.out.println("Done");
    }
}
