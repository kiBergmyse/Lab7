package server.commands;

import common.interaction.Request;
import common.interaction.Response;

public interface Command {
    Response execute(Request request);
    String getName();
    String getDescription();
}