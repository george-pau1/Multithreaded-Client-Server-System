package Client;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Consumer;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.net.Socket;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import Message.Message;
import library.Item;
import library.User;

public class Client {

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
    
        Message request = new Message(variables[0], variables[1], variables[2], variables[3]);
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
       //         requestCatalog();
                while (true) {
                    String input = consoleInput.nextLine();
                    String[] variables = input.split(",");
                    Message request = new Message(
                        variables[0],
                        variables[1],
                        variables[2],
                        variables[3]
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
        // if (messageCallback != null) {
        //     messageCallback.accept(input);  // forward raw string to UI
        // }
   //     System.out.println("Raw input from server:\n" + input);
        Gson gson = new Gson();
        Message msg = gson.fromJson(input, Message.class);
        if(msg.command.equals("CATALOG"))
        {
            //Comes here if reqeusting a Catalog
            Type type = new TypeToken<Map<String, ArrayList<Item>>>(){}.getType();
            Map<String, ArrayList<Item>> catalog = gson.fromJson(msg.input, type);

            // for (Map.Entry<String, ArrayList<Item>> entry : catalog.entrySet()) {
            //     System.out.println(entry.getKey() + "/" + entry.getValue());
            // }
            ClientUI.receiveCatalog(catalog);  // Send to UI
            System.out.println("Received Catalog and sent to UI");
        }

        if(msg.command.equals("RETURNUSERITEMS")) {
            Type type = new TypeToken<Map<String, ArrayList<Item>>>(){}.getType();
            Map<String, ArrayList<Item>> catalog = gson.fromJson(msg.input, type);
            ClientUI.receiveUserCatalog(catalog);  // Send to UI
            System.out.println("Received Catalog and sent to UI");
        }
        

        if(msg.command.equals("BORROWRESULT"))
        {
            if(msg.input.equals("BORROWED"))
            {
                //Should come here if its a successful borrow
                ClientUI.showAlert("success", msg.type, "Successfully Borrowed"); // Send the title of the item successfully borrowed
            }
            else{
                //Not successful borrow:
                ClientUI.showAlert("fail", msg.type, "Failed to Borrow"); // Send the reasoning why it wasn't successful
            }
        }

        if(msg.command.equals("RETURNRESULT"))
        {
            if(msg.input.equals("RETURNED"))
            {
                //Should come here if its a successful borrow
                ClientUI.showAlert("success", msg.type, "Successfully Returned"); // Send the title of the item successfully borrowed
            }
            else{
                //Not successful borrow:
                ClientUI.showAlert("fail", msg.type, "Failed to Return: Item Already Checked Out"); // Send the reasoning why it wasn't successful
            }
        }

        else if (msg.command.equals("VALIDATERESULT")) {
            if (messageCallback != null) {
                messageCallback.accept(msg.input);
            }
        }

        else if (msg.command.equals("RESETPASSWORDRESULT")) {
            if (messageCallback != null) {
                messageCallback.accept(msg.input);
            }
        }

        else if (msg.command.equals("GETALLUSERS")) {
            if (messageCallback != null) {
                messageCallback.accept(input);
            }
        }
        
    }

    public void requestCatalog() {
        Gson gson = new Gson();
        Message request = new Message("GET", "", "", "");  // Only type is needed for GET
        sendToServer(gson.toJson(request));
    }

    public void requestBorrow(String type, String title, String userID)
    {
        Gson gson = new Gson();
        Item sendItem = new Item(type, null, title,null);
        Message request = new Message("BORROW", type, gson.toJson(sendItem), userID);  
        sendToServer(gson.toJson(request));
    }

    public void requestReturn(String type, String title, String userID)
    {
        Gson gson = new Gson();
        Item sendItem = new Item(type, null, title, null);
        Message request = new Message("RETURN", type, gson.toJson(sendItem), userID);
        sendToServer(gson.toJson(request));
    }

    public void requestUserItems(String username) {
        Gson gson = new Gson();
        Message request = new Message("GETUSERITEMS", "", "", username);
        sendToServer(gson.toJson(request));
    }

    public void requestAddReview(String type, String title, int stars) {
        // TODO Auto-generated method stub
        Gson gson = new Gson();
        Message request = new Message("ADDREVIEW", type, title, Integer.toString(stars));
        sendToServer(gson.toJson(request));
    }



    public void sendLoginRequest(String username, String password, java.util.function.Consumer<Boolean> callback) {
        Gson gson = new Gson();
        Message loginMessage = new Message("VALIDATEUSER", username, password, "");
        String requestJson = gson.toJson(loginMessage);
    
        sendToServer(requestJson);
    
        setOnMessageReceived(result -> {
            boolean success = result.equals("SUCCESS");
            callback.accept(success);
        });
    }

    public void requestPasswordReset(String username, String newPassword, java.util.function.Consumer<Boolean> callback) {
        
        Gson gson = new Gson();
        
        Message request = new Message("RESETPASSWORD", username, newPassword, username);
        sendToServer(gson.toJson(request));
    
        // Wait for server reply
        setOnMessageReceived(result -> {
            boolean success = result.equals("SUCCESS");
            callback.accept(success);
        });
    }
    
    
    
    public void requestAllUsers(Consumer<List<User>> callback) {
        Gson gson = new Gson();
        Message msg = new Message("GETUSERS", "", "",""); 
        sendToServer(gson.toJson(msg));

        setOnMessageReceived(result -> {
            Message response = gson.fromJson(result, Message.class);
            if (response.command.equals("GETALLUSERS")) {
                List<User> users = gson.fromJson(response.input, new TypeToken<List<User>>(){}.getType());
                for(User user: users)
                {
                    System.out.println(user);
                }
                callback.accept(users);
            }
        });
    }

    
    
    

    protected void sendToServer(String string) {
        System.out.println("Sending to server: " + string);
        toServer.println(string);
        toServer.flush();
    }

}
