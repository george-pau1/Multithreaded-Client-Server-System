import java.util.Scanner;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

class Client {

    private static String host = "127.0.0.1";
    private BufferedReader fromServer;
    private PrintWriter toServer;
    private Scanner consoleInput = new Scanner(System.in);

    private java.util.function.Consumer<String> messageCallback; // MAKE SURE TO DELETE THIS LATER

    public static void main(String[] args) {
        Client client = new Client();
        try {
            client.setUpNetworking();
            ClientUI.launchUI(client);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    

     //////////
    public void setOnMessageReceived(java.util.function.Consumer<String> callback) {
        this.messageCallback = callback;
    }

    public void sendParsedMessage(String input) {
        String[] variables = input.split(",");
        if (variables.length < 3) return;
    
        Message request = new Message(variables[0], variables[1], Integer.parseInt(variables[2]));
        Gson gson = new GsonBuilder().create();
        sendToServer(gson.toJson(request));
    }
    /////////
    

    private void setUpNetworking() throws Exception {
        @SuppressWarnings("resource")
        Socket socket = new Socket(host, 4242);
        System.out.println("Connecting to... " + socket);

        fromServer = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        toServer = new PrintWriter(socket.getOutputStream());

        Thread readerThread = new Thread(new Runnable() {
            @Override
            public void run() {
                String input;
                try {
                    while ((input = fromServer.readLine()) != null) {
                        System.out.println("From server: " + input);
                        processRequest(input);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        Thread writerThread = new Thread(new Runnable() {
            @Override
            public void run() {
                while (true) {
                    String input = consoleInput.nextLine();
                    String[] variables = input.split(",");
                    Message request = new Message(
                        variables[0],
                        variables[1],
                        Integer.valueOf(variables[2])
                    );

                    GsonBuilder builder = new GsonBuilder();
                    Gson gson = builder.create();

                    sendToServer(gson.toJson(request));
                }
            }
        });

        readerThread.start();
        writerThread.start();
    }

    protected void processRequest(String input) {
        return;
    }

    protected void sendToServer(String string) {
        System.out.println("Sending to server: " + string);
        toServer.println(string);
        toServer.flush();
    }
}
