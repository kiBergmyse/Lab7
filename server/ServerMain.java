package server;

import java.util.HashMap;
import java.util.Map;
import server.commands.*;
import server.network.TCPServ;

public class ServerMain {
    public static void main(String[] args) {
        int port = 9912;

        DatabaseManager.checkConnection();

        CollectionHandler collectionHandler = new CollectionHandler();
        collectionHandler.load(); 

        Map<String, Command> commands = new HashMap<>();
        commands.put("help", new HelpCommand(commands));
        commands.put("info", new InfoCommand(collectionHandler));
        commands.put("show", new ShowCommand(collectionHandler));
        commands.put("insert", new InsertCommand(collectionHandler));
        commands.put("update", new UpdateCommand(collectionHandler));
        commands.put("remove_key", new RemoveKeyCommand(collectionHandler));
        commands.put("clear", new ClearCommand(collectionHandler));
        commands.put("execute_script", new ExecuteCommand());
        commands.put("exit", new ExitCommand());
        commands.put("history", new HistoryCommand(collectionHandler));
        commands.put("replace_if_greater", new ReplaceIfGreaterCommand(collectionHandler));
        commands.put("replace_if_lowe", new ReplaceIfLoweCommand(collectionHandler));
        commands.put("average_of_budget", new AverageOfBudgetCommand(collectionHandler));
        commands.put("group_counting_by_operator", new GroupCountingByOperatorCommand(collectionHandler));
        commands.put("filter_by_oscars_count", new FilterByOscarsCountCommand(collectionHandler));

        TCPServ server = new TCPServ(port, commands, collectionHandler);
        
        try {
            server.start();
        } catch (Exception e) {
            System.err.println("Ошибка сервера: " + e.getMessage());
        }
    }
}