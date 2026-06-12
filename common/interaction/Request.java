package common.interaction;

import java.io.Serializable;

/**
 * Класс запроса, который клиент отправляет на сервер.
 */
public class Request implements Serializable {
    private static final long serialVersionUID = 666L;

    private final String commandName;
    private final String args;
    private final Serializable object; 
    private String login;
    private String password;

    public Request(String commandName, String args, Serializable object, String login, String password) {
        this.commandName = commandName;
        this.args = args;
        this.object = object;
        this.login = login;
        this.password = password;
    }

    public Request(String commandName, String args, String login, String password) {
        this(commandName, args, null, login, password);
    }

    public Request(String commandName, String login, String password) {
        this(commandName, null, null, login, password);
    }

    public String getCommandName() {
        return commandName;
    }

    public String getArgs() {
        return args;
    }

    public Serializable getObject() {
        return object;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    @Override
    public String toString() {
        return "Request[" + commandName + (args != null ? ", args: " + args : "") + (object != null ? ", with object" : "") + ", user: " + login + "]";
    }
}