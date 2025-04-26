package Server;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.Writer;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import library.*;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import Message.Message;


public class Server {

    protected Map<String, ArrayList<Item>> catalog;

    public static void main(String[] args) {
        new Server().runServer();

        // List<User> users = new ArrayList<>();

        // // Add users (example)
        // users.add(new User("jake", "jakePass123"));
        // users.add(new User("paul", "paulSecure456"));
        // users.add(new User("charlie", "charliePwd789"));
        // users.add(new User("george", "gp2015"));



        // // Gson instance with pretty printing
        // Gson gson = new GsonBuilder().setPrettyPrinting().create();

        // try (FileWriter writer = new FileWriter("users.json")) {
        //     gson.toJson(users, writer);
        //     System.out.println("JSON file created successfully.");
        // } catch (IOException e) {
        //     e.printStackTrace();
        // }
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

        catalog = readFile();
        for (String key : catalog.keySet()) 
        {
            for(int i = 0; i<catalog.get(key).size(); i++)
            {
                System.out.println(catalog.get(key).get(i).toString());
            }
        }
        
        while (true) {
            Socket clientSocket = serverSock.accept();
            System.out.println("Connecting to... " + clientSocket);

            ClientHandler handler = new ClientHandler(this, clientSocket);
            this.handlers.add(handler);

            Thread t = new Thread(handler);
            t.start();
        }
    }

    protected void processRequest(String input, ClientHandler handler) {
        String output = "Error";
        Gson gson = new Gson();
        Message message = gson.fromJson(input, Message.class);
        try {
            
            
            //Comes here if Get Request
            if(message.command.equals("GET"))
            {
                Map<String, ArrayList<Item>> catalog = this.catalog;
                String catalogJson = gson.toJson(catalog);
                
                Message response = new Message("CATALOG", "", catalogJson, ""); 
                String responseJson = gson.toJson(response); 
                System.out.println("Received Get Request");
                handler.sendToClient(responseJson);
                return;
            }

            if (message.command.equals("BORROW")) {
            
                // 1. Deserialize the incoming item request
                Item requestedItem = gson.fromJson(message.input, Item.class);

                Message response = new Message("BORROWRESULT", "", "Not Available", message.sender); //Starts with assuming good
                
                System.out.println(message.input);
                // 2. Check if the catalog has this type (e.g., "Book")
                if (catalog.containsKey(requestedItem.getType())) {
                    ArrayList<Item> items = catalog.get(requestedItem.getType());
            
                    // 3. Loop through items to find a match
                    boolean found = false;
                    for (Item item : items) {
                        if (item.getTitle().equals(requestedItem.getTitle())) {
                            // 4. Check if it's already checked out
                            if (item.getCheckedOutBy() == null || item.getCheckedOutBy().isEmpty()) {
                                // 5. Set borrower
                                item.setCheckedOutBy(message.sender); // <-- update the value
                                saveToFile(catalog); // Save the new catalog to file
                                System.out.println("Borrowed");

                                response.setInput("BORROWED"); // Makes the input of the message notNull to showcase valid borrow
                                response.setType(requestedItem.getTitle()); // Sender includes the title now
                                String responseJson = gson.toJson(response);
                                handler.sendToClient(responseJson);
                            } else {
                                response.setInput("ALREADY BORROWED");
                                String responseJson = gson.toJson(response); // Send the null string to showcase invalid
                                handler.sendToClient(responseJson);
                            }
                            found = true;
                            break;
                        }
                    }
            
                    if (!found) {
                        String responseJson = gson.toJson(response); // Send the null string to showcase invalid
                        handler.sendToClient(responseJson);
                        
                    }
            
                } else {
                    String responseJson = gson.toJson(response); // Send the null string to showcase invalid
                    handler.sendToClient(responseJson);
                }
                return;
            }
            
            

            if (message.command.equals("RETURN"))
            {
                // 1. Deserialize the incoming item request
                Item requestedItem = gson.fromJson(message.input, Item.class);

                Message response = new Message("RETURNRESULT", "", "INVALID", message.sender); //Starts with assuming good
                
                System.out.println(message.input);
                // 2. Check if the catalog has this type (e.g., "Book")
                if (catalog.containsKey(requestedItem.getType())) {
                    ArrayList<Item> items = catalog.get(requestedItem.getType());
            
                    // 3. Loop through items to find a match
                    boolean found = false;
                    for (Item item : items) {
                        if (item.getTitle().equals(requestedItem.getTitle())) {
                            // 4. Check it's checked out
                            if (item.getCheckedOutBy() != null) {
                                // 5. Set borrower to null
                                item.setCheckedOutBy(null); // <-- update the value to no one borrowing right now
                                saveToFile(catalog); // Save this to file as well
                                System.out.println("Returned");

                                response.setInput("RETURNED"); // Makes the input of the message notNull to showcase valid borrow
                                response.setType(requestedItem.getTitle()); // Sender includes the title now
                                String responseJson = gson.toJson(response);
                                handler.sendToClient(responseJson);
                            } else {
                                response.setInput("NOTRETURNED");
                                String responseJson = gson.toJson(response); // Send the null string to showcase invalid
                                handler.sendToClient(responseJson);
                            }
                            found = true;
                            break;
                        }
                    }
            
                    if (!found) {
                        String responseJson = gson.toJson(response); // Send the null string to showcase invalid
                        handler.sendToClient(responseJson);
                        
                    }
            
                } else {
                    String responseJson = gson.toJson(response); // Send the null string to showcase invalid
                    handler.sendToClient(responseJson);
                }
                return;
            }

            if (message.command.equals("GETUSERITEMS"))
            {
                Map<String, ArrayList<Item>> userItems = new HashMap<>();

                for (Map.Entry<String, ArrayList<Item>> entry : this.catalog.entrySet()) {
                    ArrayList<Item> filteredList = new ArrayList<>();
                
                    for (Item item : entry.getValue()) {
                        if (item.getCheckedOutBy().equals(message.sender)) {
                            filteredList.add(item); 
                        }
                    }
                
                    if (!filteredList.isEmpty()) {
                        userItems.put(entry.getKey(), filteredList);
                    }
                }



                String userItemsJson = gson.toJson(userItems);
                
                Message response = new Message("RETURNUSERITEMS", "", userItemsJson, ""); 
                String responseJson = gson.toJson(response); 
                System.out.println("Received GetUserItems Request");
                handler.sendToClient(responseJson);
                return;
            }

            if( message.command.equals("ADDREVIEW"))
            {
                String type = message.type; 
                String title = message.input;

                ArrayList<Item> items = catalog.get(type);

                if (items != null) {
                    for (Item item : items) {
                        if(item.getTitle().equals(title))
                        {
                            item.addReview(message.sender);
                            for(Integer i: item.getReviews())
                            {
                                System.out.println("HERE"+i);
                            }
                        }
                    }
                    saveToFile(catalog);
                }
                else{
                    System.out.println("Didn't add any reviews");
                }
            }

            
            if (message.command.equals("VALIDATEUSER")) {
                try {
                    Reader reader = new FileReader("users.json");
                    List<User> users = gson.fromJson(reader, new TypeToken<List<User>>(){}.getType());
                    reader.close();
            
                    boolean valid = false;
                    for (User user : users) {
                        if (user.getUsername().equals(message.type) && 
                            user.getPassword().equals(message.input)) {
                            valid = true;
                            break;
                        }
                    }
            
                    Message response;
                    if (valid) {
                        response = new Message("VALIDATERESULT", "", "SUCCESS", message.sender);
                    } else {
                        response = new Message("VALIDATERESULT", "", "FAILURE", message.sender);
                    }
            
                    String responseJson = gson.toJson(response);
                    handler.sendToClient(responseJson);
            
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            
         
            if (message.command.equals("RESETPASSWORD")) {
                
                String targetUsername = message.type;
                String newPassword = message.input;
            
                List<User> users;
                try (Reader reader = new FileReader("users.json")) {
                    users = gson.fromJson(reader, new TypeToken<List<User>>() {}.getType());
                }
            
                boolean found = false;
                for (User user : users) {
                    if (user.getUsername().equals(targetUsername)) {
                        user.resetPassword(newPassword);
                        found = true;
                        break;
                    }
                }
            
                if (found) {
                    try (Writer writer = new FileWriter("users.json")) {
                        gson.toJson(users, writer);
                    }
                }
                Message response;
                if (found) {
                    response = new Message("RESETPASSWORDRESULT", "", "SUCCESS", message.sender);
                } else {
                    response = new Message("RESETPASSWORDRESULT", "", "FAILURE", message.sender);
                }
                String responseJson = gson.toJson(response);
                handler.sendToClient(responseJson);
                return;
            }
            
            // if (!catalog.containsKey(message.type)) {
            //     catalog.put(message.type, new ArrayList<>()); //Create new list
            // }
            // switch (message.type) {
            //     case "Book":
            //         catalog.get(message.type).add(new Book());
            //         saveToFile(catalog);
            //         output = "New Book";
            //         break;
            //     case "Item":
            //         catalog.get(message.type).add(new Item());
            //         saveToFile(catalog);
            //         output = "New Item";
            //         break;
            // }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected Map<String, ArrayList<Item>> readFile()
    {
        //Map of type to list of items
        Map<String, ArrayList<Item>> catalog = new HashMap<>();
        Gson gson = new Gson(); 
        try{
          //  Reader reader = new FileReader("../catalog.json");


          System.out.println("Available Resources:");
            while (Thread.currentThread().getContextClassLoader().getResources("").hasMoreElements()) {
                System.out.println(Thread.currentThread().getContextClassLoader().getResources("").nextElement());
            }

          InputStream inputStream = getClass().getClassLoader().getResourceAsStream("savedcatalog.json");
          if (inputStream == null) {
              throw new FileNotFoundException("savedcatalog.json not found in resources");
          }
          Reader reader = new InputStreamReader(inputStream);
          


     //       catalog = gson.fromJson(reader, new TypeToken<List<Item>>(){}.getType());
            JsonObject object = gson.fromJson(reader, JsonObject.class); // Superclass to cast down when traversing
            
            //Create map of all the items in json
            //This creates list of maps with json keys as keys and values of the variables as the values
            List<Map<String, Object>> rawItems = gson.fromJson(reader, new TypeToken<List<Map<String, Object>>>(){}.getType());

            // Map<Item, Integer> catalog = new HashMap();

            // for (Map<String, Object> map : rawItems) {
                
            //     //Get the type of the object:
            //     String type = (String) map.get("type"); // Have to cast since it's an object returned

            //     String typeClass = "library."+type;

            //     Class<?> c = Class.forName(typeClass);
                

            //     //NOW NEED TO DO THIS to ENSURE compiler knows all the potential classes are subclass of Item:
            //     Class<? extends Item> itemClass = c.asSubclass(Item.class);

            //     //Need to convert it back to json to get the actual object as a whole
            //     String json = gson.toJson(map);

            //     //Now add the entire object to the map
            //     if (!catalog.containsKey(type)) {
            //         catalog.put(type, new ArrayList<>()); //Create new list
            //     }
                
            //     //Get the entire object from orignal json
                

            //     // Add to the list for key
            //     catalog.get(type).add(gson.fromJson(json, itemClass));
            // }
            
            

            for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            String type = entry.getKey();
            JsonArray array = entry.getValue().getAsJsonArray();

            ArrayList<Item> itemList = new ArrayList<>();

            for (JsonElement element : array) {
                Item item;

                if (type.equals("Book")) {
                    item = gson.fromJson(element, Book.class);
                } else { // default to Item
                    item = gson.fromJson(element, Item.class);
                }

                itemList.add(item);
            }
            catalog.put(type, itemList);
            }
            reader.close();
        }
        catch(Exception ex)
        {
            System.out.println("Exception 1 "+ex.getMessage());
            System.out.println("Exception 1 "+ex.getCause());
        }
        return catalog;
    }

    protected void saveToFile(Map<String, ArrayList<Item>> items)
    {
        try{
            Gson gson = new Gson();

            Writer writer = new FileWriter("savedcatalog.json");
            System.out.println("Saved in File");
            gson.toJson(items, writer);
            writer.close();
        }
        catch(Exception ex)
        {
            System.out.println("Exception: 2 "+ex.getMessage());
        }
    }
}
