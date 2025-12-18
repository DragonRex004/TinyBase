package de.dragonrex.commands;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class CommandManager {
    private final Map<String, Command> commands = new HashMap<>();

    public void register(Command command) {
        commands.put(command.name(), command);
    }

    public boolean execute(String input) {
        if (input == null || input.isBlank()) return true;

        String[] parts = input.split("\\s+");
        String label = parts[0];
        String[] args = Arrays.copyOfRange(parts, 1, parts.length);

        Command command = commands.get(label);
        if (command == null) {
            System.err.println("Unknown Command: " + label);
            return true;
        }

        command.execute(args);
        return true;
    }

    public Collection<Command> getCommands() {
        return commands.values();
    }
}
