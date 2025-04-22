package Message;
public class Message {
    public String type;
    public String input;
    public String sender;

    public Message() {
        this.type = "";
        this.input = "";
        this.sender = "";
    }

    public Message(String type, String input, String sender) {
        this.type = type;
        this.input = input;
        this.sender = sender; 
    }
}
