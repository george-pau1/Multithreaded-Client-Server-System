package Message;
public class Message {
    public String type;
    public String input;

    public Message() {
        this.type = "";
        this.input = "";
    }

    public Message(String type, String input) {
        this.type = type;
        this.input = input;
    }
}
