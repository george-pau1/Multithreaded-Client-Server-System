package Server;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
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
import com.google.gson.reflect.TypeToken;

import Message.Message;


class Server {

    protected Map<String, ArrayList<Item>> catalog;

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

        catalog = readFile();
        for (String key : catalog.keySet()) 
        {
            for(int i = 0; i<catalog.get(key).size(); i++)
            {
                System.out.println(catalog.get(key).get(i).toString());
            }
        }

        saveToFile(catalog);
        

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
        System.out.println("input");
        Message message = gson.fromJson(input, Message.class);

        System.out.println("input");

        try {
            
            
            //Comes here if Get Request
            if(message.type.equals("GET"))
            {
                Map<String, ArrayList<Item>> catalog = this.catalog;
                String catalogJson = gson.toJson(catalog);
                
                Message response = new Message("CATALOG", catalogJson, ""); 
                String responseJson = gson.toJson(response); 
                System.out.println("Received Get Request");
                handler.sendToClient(responseJson);
                return;
            }

            if (message.type.equals("BORROW")) {
            
                // 1. Deserialize the incoming item request
                Item requestedItem = gson.fromJson(message.input, Item.class);
            
                // 2. Check if the catalog has this type (e.g., "Book")
                if (catalog.containsKey(requestedItem.getType())) {
                    ArrayList<Item> items = catalog.get(requestedItem.getType());
            
                    // 3. Loop through items to find a match
                    boolean found = false;
                    for (Item item : items) {
                        if (item.equals(requestedItem)) {
                            // 4. Check if it's already checked out
                            if (item.getCheckedOutBy() == null || item.getCheckedOutBy().isEmpty()) {
                                // 5. Set borrower
                                item.setCheckedOutBy(message.sender); // <-- update the value
                                handler.sendToClient("BORROWED");
                            } else {
                                handler.sendToClient("ALREADY BORROWED");
                            }
                            found = true;
                            break;
                        }
                    }
            
                    if (!found) {
                        handler.sendToClient("NOT EXISTS");
                    }
            
                } else {
                    handler.sendToClient("NOT EXISTS");
                }
            }
            
            

            if (!catalog.containsKey(message.type)) {
                catalog.put(message.type, new ArrayList<>()); //Create new list
            }

            switch (message.type) {
                case "Book":
                    catalog.get(message.type).add(new Book());
                    output = "New Book";
                    break;
                case "Item":
                    catalog.get(message.type).add(new Item());
                    output = "New Item";
                    break;
                // case "strip":
                //     temp = message.input.replace(" ", "");
                //     break;
            }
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


           Reader reader = new FileReader("catalog.json");


     //       catalog = gson.fromJson(reader, new TypeToken<List<Item>>(){}.getType());

            
            //Create map of all the items in json
            //This creates list of maps with json keys as keys and values of the variables as the values
            List<Map<String, Object>> rawItems = gson.fromJson(reader, new TypeToken<List<Map<String, Object>>>(){}.getType());

            // Map<Item, Integer> catalog = new HashMap();

            for (Map<String, Object> map : rawItems) {
                
                //Get the type of the object:
                String type = (String) map.get("type"); // Have to cast since it's an object returned

                String typeClass = "library."+type;

                Class<?> c = Class.forName(typeClass);
                

                //NOW NEED TO DO THIS to ENSURE compiler knows all the potential classes are subclass of Item:
                Class<? extends Item> itemClass = c.asSubclass(Item.class);

                //Need to convert it back to json to get the actual object as a whole
                String json = gson.toJson(map);

                //Now add the entire object to the map
                if (!catalog.containsKey(type)) {
                    catalog.put(type, new ArrayList<>()); //Create new list
                }
                
                //Get the entire object from orignal json
                

                // Add to the list for key
                catalog.get(type).add(gson.fromJson(json, itemClass));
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
            gson.toJson(items, writer);
            writer.close();
        }
        catch(Exception ex)
        {
            System.out.println("Exception: 2 "+ex.getMessage());
        }
    }
}
