import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import com.google.gson.Gson;

class Server {

    public static void main(String[] args) {
        new Server().runServer();
    }

    private List<ClientHandler> handlers = new ArrayList<>();

    private void runServer() {
        try {
            setUpNetworking();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setUpNetworking() throws Exception {
        @SuppressWarnings("resource")
        ServerSocket serverSock = new ServerSocket(4242);

        while (true) {
            Socket clientSocket = serverSock.accept();
            System.out.println("Connecting to... " + clientSocket);

            ClientHandler handler = new ClientHandler(this, clientSocket);
            this.handlers.add(handler);

            Thread t = new Thread(handler);
            t.start();
        }
    }

    protected void processRequest(String input) {
        String output = "Error";
        Gson gson = new Gson();
        Message message = gson.fromJson(input, Message.class);

        try {
            String temp = "";

            switch (message.type) {
                case "upper":
                    temp = message.input.toUpperCase();
                    break;
                case "lower":
                    temp = message.input.toLowerCase();
                    break;
                case "strip":
                    temp = message.input.replace(" ", "");
                    break;
            }

            output = "";
            for (int i = 0; i < message.number; i++) {
                output += temp + " ";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

       
    }
}
