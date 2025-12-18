package de.dragonrex.commands;

public interface Command {
    String name();
    String desc();
    void execute(String[] args);
}
