package server.commands;

import common.interaction.Request;
import common.interaction.Response;

public class ExitCommand implements Command {
    @Override
    public Response execute(Request request) {
        return new Response("Завершение работы", true);
    }

    @Override
    public String getName() {
        return "exit";
    }
    @Override
    public String getDescription() { 
        return "завершить работу";

    }
}