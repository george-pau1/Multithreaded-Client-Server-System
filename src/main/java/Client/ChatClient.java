package main.java.Client;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;
import java.util.Scanner;

public class ChatClient {
    public static void main(String[] args) throws Exception {
        String ipAddress = InetAddress.getLocalHost().getHostAddress();
        System.out.println("IP: " + ipAddress);

        Socket socket = new Socket(ipAddress, 5000);
        InputStreamReader streamReader = new InputStreamReader(socket.getInputStream());
        BufferedReader reader = new BufferedReader(streamReader);
        PrintWriter writer = new PrintWriter(socket.getOutputStream());

        Thread th = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    while (true) {
                        String message = reader.readLine();
                        System.out.println("FROM CHAT: " + message);
                    }
                } catch (IOException ioe) {
                    // Handle exception if needed
                }
            }
        });
        th.start();

        Scanner scanner = new Scanner(System.in);
        String input;
        while ((input = scanner.nextLine()) != null) {
            writer.println(input);
            writer.flush();
        }
    }
}
