package server.commands;

import common.interaction.Request;
import common.interaction.Response;
import java.util.Map;

/** Команда для вывода справочной информации. */

public class HelpCommand implements Command {
    /** Карта всех доступных команд в системе */
    private final Map<String, Command> commands;

    /**
     * Конструктор
     * @param commands Карта команд, хранящаяся в {@link handlers.Console}.
     */
    public HelpCommand(Map<String, Command> commands) {
        this.commands = commands;
    }

    /**
     * Выводит список всех доступных команд вместе с их описанием.
     * @param args Аргументы команды (не требуются).
     */
    @Override
    public Response execute(Request request) {
        StringBuilder sb = new StringBuilder("Список доступных команд:\n");
        for (Command command : commands.values()) {
            sb.append(command.getName()).append(": ").append(command.getDescription()).append("\n");
        }
        return new Response(sb.toString(), true);
    }

    /** @return Имя команды. */
    @Override
    public String getName() {
        return "help";
    }
    
    /** @return Описание команды. */
    @Override
    public String getDescription() {
        return "вывести справку по доступным командам";
    }
}