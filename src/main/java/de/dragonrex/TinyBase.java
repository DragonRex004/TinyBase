package de.dragonrex;

import de.dragonrex.commands.CommandManager;
import de.dragonrex.commands.impl.ExitCommand;
import de.dragonrex.commands.impl.HelpCommand;
import de.dragonrex.database.commands.CreateDatabaseFile;
import de.dragonrex.database.commands.LoadDatabaseFile;
import de.dragonrex.server.DatabaseServer;
import org.jline.reader.EndOfFileException;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.reader.UserInterruptException;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

public class TinyBase {
    static void main() {
        try {
            DatabaseServer server = new DatabaseServer(8080);
            server.start();

            Terminal terminal = TerminalBuilder.builder()
                    .system(true)
                    .build();

            LineReader reader = LineReaderBuilder.builder()
                    .terminal(terminal)
                    .build();

            CommandManager commandManager = new CommandManager();

            commandManager.register(new ExitCommand());
            commandManager.register(new HelpCommand(commandManager));
            commandManager.register(new CreateDatabaseFile());
            commandManager.register(new LoadDatabaseFile());

            System.out.println("TinyBase");
            System.out.println("Enter 'help' for Commands");

            while (true) {
                try {
                    String line = reader.readLine("> ");
                    commandManager.execute(line);
                } catch (UserInterruptException e) {
                    // CTRL+C
                } catch (EndOfFileException e) {
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
