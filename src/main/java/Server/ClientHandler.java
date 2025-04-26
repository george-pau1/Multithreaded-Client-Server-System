package main.java.Server;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.IOException;
import java.net.Socket;
import com.google.gson.Gson;

class ClientHandler extends Server implements Runnable{
    private Server server;
    private Socket clientSocket;
    private BufferedReader fromClient;
    private PrintWriter toClient;

    protected ClientHandler(Server server, Socket clientSocket) {
        this.server = server;
        this.clientSocket = clientSocket;

        try {
            fromClient = new BufferedReader(
                new InputStreamReader(this.clientSocket.getInputStream())
            );
            toClient = new PrintWriter(this.clientSocket.getOutputStream());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    protected void sendToClient(String string) { //// MIGHT NEED TO CHANGE THIS BACK TO PROTECTED
        System.out.println("Sending to client: " + string);
        toClient.println(string);
        toClient.flush();
    }

    @Override
    public void run() {
        String input;

        try {
            while ((input = fromClient.readLine()) != null) {
                System.out.println("From client: " + input);
                server.processRequest(input, this);  // pass the handler itself

                System.out.println("Done processing request");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
