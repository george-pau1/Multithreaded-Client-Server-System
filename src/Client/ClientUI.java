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



        // Sample 
        // ObservableList<Item> sampleItems = FXCollections.observableArrayList(
        //     new Item("Book", null),
        //     new Item("DVD", null),
        //     new Item("Magazine", null)
        // );
        // itemTable.setItems(sampleItems);

        Button borrowButton = new Button("Borrow Selected");
        Button returnButton = new Button("Return Selected");
        Button logoutButton = new Button("Logout");
        Button quitButton = new Button("Quit");

        HBox buttonBar = new HBox(borrowButton, returnButton, logoutButton, quitButton);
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
    //            clientInstance.sendReturnRequest(selected.getType());
            }
        });

        logoutButton.setOnAction(e -> {
    //        clientInstance.logout();
            
            showLoginWindow(primaryStage);
            Platform.exit(); // Will this throw any issues????
        });

        quitButton.setOnAction(e -> Platform.exit());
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


    public static void receiveSuccessBorrow(String title) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Borrow Success");
            alert.setHeaderText("You successfully borrowed: " + title);
            alert.showAndWait();
        });
    }
    
    public static void receiveNotSuccessBorrow(String reason) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Borrow Failed");
            alert.setHeaderText("Could not borrow item.");
            alert.setContentText("Reason: " + reason);
            alert.showAndWait();
        });
    }
    
    
}

