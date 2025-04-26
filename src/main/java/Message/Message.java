package main.java.Message;
public class Message {
    public String command;
    public String type; 
    public String input;
    public String sender;

    public Message() {
        this.command = "";
        this.type = "";
        this.input = "";
        this.sender = "";
    }

    public Message(String command, String type, String input, String sender) {
        this.command = command;
        this.type = type;
        this.input = input;
        this.sender = sender; 
    }

    public void setInput(String in)
    {
        input = in;
    }

    public void setSender(String se)
    {
        sender = se;
    }

    public void setType(String t)
    {
        type = t;
    }

    public void setCommand(String c)
    {
        command  = c;
    }

    public String getCommand(String c)
    {
        return c;
    }
}
