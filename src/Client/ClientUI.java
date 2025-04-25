package Client;
import java.util.ArrayList;
import java.util.Map;

import com.google.gson.Gson;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import library.Item;

public class ClientUI extends Application {

    private static Client clientInstance;
    private static ClientUI instance;

    private String username;
    private String password;

    private ObservableList<Item> itemData = FXCollections.observableArrayList();
    private TableView<Item> itemTable = new TableView<>();

    public ClientUI() {
        instance = this;
    }


    public static void launchUI(Client client) {
        clientInstance = client;
        launch();
    }

    @Override
    public void start(Stage primaryStage) {
        showLoginWindow(primaryStage);
        clientInstance.requestCatalog(); 
    }

    private void showLoginWindow(Stage primaryStage) {
        Stage loginStage = new Stage();
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        Button loginButton = new Button("Login");

        VBox loginLayout = new VBox(usernameField, passwordField, loginButton);
        loginLayout.setSpacing(10);
        loginLayout.setPadding(new Insets(10));
        Scene loginScene = new Scene(loginLayout, 300, 150);
        loginStage.setScene(loginScene);
        loginStage.setTitle("Library Login");
        loginStage.show();

        loginButton.setOnAction(e -> {
            username = usernameField.getText();
            password = passwordField.getText();
     //       if (clientInstance.login(username, password)) {
   //             loginStage.close();
                //clientInstance.requestUserItems(username);
                showLibraryWindow(primaryStage);

     //       } else {
    //            showAlert("Login failed. Try again.");
     //       }
        });
    }

    private void showLibraryWindow(Stage primaryStage) {

        itemTable.setItems(itemData); // Gets the key value pairs from the catalog

        TextField searchField = new TextField();
        searchField.setPromptText("Search items...");
        Button searchButton = new Button("Search");

        HBox searchBar = new HBox(searchField, searchButton);
        searchBar.setSpacing(10);

        TableColumn<Item, String> typeColumn = new TableColumn<>("Type");
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));

        TableColumn<Item, String> nameColumn = new TableColumn<>("Title");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("title"));

        itemTable.getColumns().add(typeColumn);
        itemTable.getColumns().add(nameColumn);

        Button borrowButton = new Button("Borrow Selected");
        Button returnButton = new Button("Return Selected");
        Button myItemsButton = new Button("My Items");
            myItemsButton.setOnAction(e -> {
                clientInstance.requestUserItems(username);
            });
        

        Button logoutButton = new Button("Logout");
        Button quitButton = new Button("Quit");

        HBox buttonBar = new HBox(borrowButton, returnButton, myItemsButton, logoutButton, quitButton);
        buttonBar.setSpacing(10);

        VBox layout = new VBox(searchBar, itemTable, buttonBar);
        layout.setSpacing(10);
        layout.setPadding(new Insets(10));

        Scene scene = new Scene(layout, 600, 400);
        primaryStage.setTitle("Library System");
        primaryStage.setScene(scene);
        primaryStage.show();

        borrowButton.setOnAction(e -> {
            Item selected = itemTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                clientInstance.requestBorrow(selected.getType(), selected.getTitle(), username); // Get the title
            }
        });


        returnButton.setOnAction(e -> {
            Item selected = itemTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                clientInstance.requestReturn(selected.getType(), selected.getTitle(), username);
            }
        });

        logoutButton.setOnAction(e -> {
    //        clientInstance.logout();
            
            showLoginWindow(primaryStage);
            Platform.exit(); // Will this throw any issues????
        });

        quitButton.setOnAction(e -> Platform.exit());
    }

    public void showMyItems(Map<String, ArrayList<Item>> myItemsMap) {
        Stage myItemsStage = new Stage();
        TableView<Item> myItemsTable = new TableView<>();
        ObservableList<Item> myItemsData = FXCollections.observableArrayList();
    
        // Set up columns
        TableColumn<Item, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
    
        TableColumn<Item, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
    
        myItemsTable.getColumns().addAll(typeCol, titleCol);
    
        // Populate the table
        for (ArrayList<Item> itemList : myItemsMap.values()) {
            myItemsData.addAll(itemList);
        }
        myItemsTable.setItems(myItemsData);
    
        VBox layout = new VBox(new Label("Items You Checked Out:"), myItemsTable);
        layout.setSpacing(10);
        layout.setPadding(new Insets(10));
    
        Scene scene = new Scene(layout, 400, 300);
        myItemsStage.setScene(scene);
        myItemsStage.setTitle("My Checked Out Items");
        myItemsStage.show();
    }
    

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText("Invalid Action");
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void receiveCatalog(Map<String, ArrayList<Item>> catalog) {
        if (instance != null) {
            instance.updateCatalog(catalog);
        }
    }
    
    private void updateCatalog(Map<String, ArrayList<Item>> catalog) {
        Platform.runLater(() -> {
            itemData.clear();
            for (ArrayList<Item> itemList : catalog.values()) {
                itemData.addAll(itemList);
            }
        });
    }

    private void updateUserCatalog(Map<String, ArrayList<Item>> userCatalog) {
        Platform.runLater(() -> {
            itemData.clear();
            for (ArrayList<Item> itemList : userCatalog.values()) {
                itemData.addAll(itemList);
            }
        });
    }


    public static void showAlert(String type, String title, String message) {
        Platform.runLater(() -> {
            Alert.AlertType alertType;
    
            if (type.equals("success")) {
                alertType = Alert.AlertType.INFORMATION;
            } else if (type.equals("fail")) {
                alertType = Alert.AlertType.WARNING;
            } else {
                alertType = Alert.AlertType.NONE;
            }
    
            Alert alert = new Alert(alertType);
            alert.setTitle(title);
            alert.setHeaderText(message);
            alert.showAndWait();
        });
    }


    public static void receiveUserCatalog(Map<String, ArrayList<Item>> catalog) {
        if (instance != null) {
            instance.updateUserCatalog(catalog);
        }
    }
}

