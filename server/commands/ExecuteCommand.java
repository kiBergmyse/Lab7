package server.commands;

import common.interaction.Request;
import common.interaction.Response;

public class ExecuteCommand implements Command {
    @Override
    public Response execute(Request request) {
        return new Response("Выполнение скрипта завершено.", true);
    }

    @Override public String getName() {
        return "execute_script";
    }
    @Override public String getDescription() {
        return "исполнить скрипт из указанного файла";
    }
}