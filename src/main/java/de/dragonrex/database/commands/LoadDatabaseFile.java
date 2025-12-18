package de.dragonrex.database.commands;

import de.dragonrex.commands.Command;
import de.dragonrex.database.Database;
import de.dragonrex.storage.SingleFileStorage;

import java.io.File;

public class LoadDatabaseFile implements Command {
    @Override
    public String name() {
        return "loadDb";
    }

    @Override
    public String desc() {
        return "Load a database file";
    }

    @Override
    public void execute(String[] args) {

        SingleFileStorage<Database> storage =
                new SingleFileStorage<>(
                        new File("secure/" + args[0] + ".kryo"),
                        Database.class,
                        Integer.parseInt(args[1]),
                        args[2]
                );

        System.out.println("Loading database from file...");
        Database loaded = storage.load();
        System.out.println(loaded);
        System.out.println("Done");
    }
}
