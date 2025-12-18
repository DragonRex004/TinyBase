package de.dragonrex.commands.impl;

import de.dragonrex.commands.Command;

public class ExitCommand implements Command {

    @Override
    public String name() {
        return "exit";
    }

    @Override
    public String desc() {
        return "Beendet das Programm";
    }

    @Override
    public void execute(String[] args) {
        System.out.println("Bye 👋");
        System.exit(0);
    }
}

