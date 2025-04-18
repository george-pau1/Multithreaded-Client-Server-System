public class Message {
    public String type;
    public String input;
    public int number;

    public Message() {
        this.type = "";
        this.input = "";
        this.number = 0;
    }

    public Message(String type, String input, int number) {
        this.type = type;
        this.input = input;
        this.number = number;
    }
}
