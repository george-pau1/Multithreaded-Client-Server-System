package Client;
import java.io.InputStream;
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
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import library.Item;
import library.User;
import javafx.scene.media.AudioClip;

public class ClientUI extends Application {

    private static Client clientInstance;
    private static ClientUI instance;

    private String username;
    private String password;

    private ObservableList<Item> itemData = FXCollections.observableArrayList();

    private AudioClip checkoutSound;
    private AudioClip returnSound;
    private AudioClip invalidLoginSound;
    private AudioClip inLibrarySound;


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

        //Load all sounds:
        checkoutSound = new AudioClip(getClass().getResource("/sounds/checkout.wav").toExternalForm());
        inLibrarySound = new AudioClip(getClass().getResource("/sounds/inlibrary.wav").toExternalForm());
        returnSound = new AudioClip(getClass().getResource("/sounds/return.wav").toExternalForm());
        invalidLoginSound = new AudioClip(getClass().getResource("/sounds/invalidLogin.wav").toExternalForm());

        //Make it loop forever
        inLibrarySound.setCycleCount(AudioClip.INDEFINITE); 

    }

    private void showLoginWindow(Stage primaryStage) {
        Stage loginStage = new Stage();
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        Button loginButton = new Button("Login");
        Button resetPasswordButton = new Button("Reset Password");

        VBox loginLayout = new VBox(usernameField, passwordField, loginButton, resetPasswordButton);
        loginLayout.setSpacing(10);
        loginLayout.setPadding(new Insets(10));
        Scene loginScene = new Scene(loginLayout, 300, 150);
        loginStage.setScene(loginScene);
        loginStage.setTitle("Library Login");
        loginStage.show();

        resetPasswordButton.setOnAction(e -> {
            username = usernameField.getText();
            password = passwordField.getText();
            if (username == null || username.isEmpty()) {
                showAlert("fail", "Error", "Please enter your username before resetting password.");
                return;
            }
        
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Reset Password");
            dialog.setHeaderText(null);
            dialog.setContentText("Enter your new password:");
        
            dialog.showAndWait().ifPresent(newPassword -> {
                if (newPassword.equals("")) {
                    showAlert("fail", "Error", "Password cannot be empty");
                    return;
                }
        
                // Send reset request with new password
                clientInstance.requestPasswordReset(username, newPassword.trim(), success -> {
                    Platform.runLater(() -> {
                        resetPasswordButton.setDisable(false);
                        if (success) {
                            showAlert("success", "Password Reset", "Your password has been successfully reset.");
                        } else {
                            showAlert("fail", "Reset Failed", "Username not found. Please try again.");
                        }
                    });
                });
            });
        });
        

        loginButton.setOnAction(e -> {
            username = usernameField.getText();
            password = passwordField.getText();
  //          checkoutSound.play(); 

            if (username.isEmpty() || password.isEmpty()) {
                showAlert("Please enter both username and password.");
                return;
            }

            // While waiting diable the button
            loginButton.setDisable(true);

            // Send login request
            clientInstance.sendLoginRequest(username, password, success -> {
                Platform.runLater(() -> {
                    loginButton.setDisable(false);
                    if (success) {
                        if(username.equals("librarian1") && password.equals("librarian123"))
                        {
                            //New window should appear here
                            loginStage.close();
                            showLibrarianWindow(); // ⬅️ New window
                        }
                        else if(username.equals("librarian45") && password.equals("librarian456"))
                        {
//New window should appear here
                            loginStage.close();
                            showLibrarianWindow(); // ⬅️ New window
                        }
                        else{
                            checkoutSound.play();
                            loginStage.close();
                            showLibraryWindow(primaryStage);
                        }
                    } else {
                        invalidLoginSound.play();
                        showAlert("Login failed. Invalid username or password.");
                    }
                });
            });
        });
    }

    private void showLibraryWindow(Stage primaryStage) {

        itemTable.setItems(itemData); // Gets the key value pairs from the catalog

        //Loop forever
        inLibrarySound.play();


        TextField searchField = new TextField();
        searchField.setPromptText("Search items...");
        Button searchButton = new Button("Search");

        searchButton.setOnAction(e -> {
            String searchFor = searchField.getText();
            boolean foundResult = false;
            if(searchFor.equals(""))
            {
                itemTable.setItems(itemData);
                foundResult = true;
            }
            ObservableList<Item> searchItems = FXCollections.observableArrayList(); // Make new filter
            
            for(Item item: itemData)
            {
                if(searchFor.equals(item.getTitle()))
                {
                    searchItems.add(item);
                    foundResult = true;
                }
            }
            if(foundResult)
            {
                itemTable.setItems(searchItems);
            }
            else{
                showAlert("Item Not Found");
            }  
        });



        //SORTING

        ChoiceBox<String> sortChoiceBox = new ChoiceBox<>();
        sortChoiceBox.getItems().addAll("Sort by Title", "Sort by Type");
        sortChoiceBox.setValue("Sort by Title"); // Default

        sortChoiceBox.setOnAction(e -> {
            String selected = sortChoiceBox.getValue();
            if (selected.equals("Sort by Title")) {
                itemData.sort((a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()));
            } else if (selected.equals("Sort by Type")) {
                itemData.sort((a, b) -> a.getType().compareToIgnoreCase(b.getType()));
            }
        });

        ChoiceBox<String> filterChoiceBox = new ChoiceBox<>();
        filterChoiceBox.getItems().addAll("All", "Book", "Movie");
        filterChoiceBox.setValue("All");

        filterChoiceBox.setOnAction(e -> {
            String selected = filterChoiceBox.getValue();
            if(selected.equals("All"))
            {
                itemTable.setItems(itemData);
            }
            else{
                ObservableList<Item> filteredItems = FXCollections.observableArrayList(); // Make new filter
                for(Item item: itemData)
                {
                    if(item.getType().equals(selected))
                    {
                        filteredItems.add(item);
                    }
                   
                }
                itemTable.setItems(filteredItems);
            }
        });


        HBox searchBar = new HBox(searchField, searchButton, sortChoiceBox, filterChoiceBox);
        searchBar.setSpacing(10);



        TableColumn<Item, String> typeColumn = new TableColumn<>("Type");
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));

        TableColumn<Item, String> nameColumn = new TableColumn<>("Title");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("title"));

        itemTable.getColumns().add(typeColumn);
        itemTable.getColumns().add(nameColumn);

        //Get items details whenever the user double cliscks the button twice
        itemTable.setRowFactory(tv -> {
            TableRow<Item> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    Item rowData = row.getItem();
                    showItemDetails(rowData);
                }
            });
            return row;
        });
        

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
                checkoutSound.play();
            }
        });


        returnButton.setOnAction(e -> {
            Item selected = itemTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                clientInstance.requestReturn(selected.getType(), selected.getTitle(), username);
                returnSound.play();
            }
        });

        logoutButton.setOnAction(e -> {
    //        clientInstance.logout();
            inLibrarySound.stop();
            showLoginWindow(primaryStage);
            Platform.exit(); // Will this throw any issues????
        });

        quitButton.setOnAction(e -> {
            Platform.exit();
            inLibrarySound.stop();
        });
    }

    private void showLibrarianWindow() {
            Stage librarianStage = new Stage();
            VBox layout = new VBox(10);
            layout.setPadding(new Insets(10));

            Label titleLabel = new Label("Manage Users");
            TableView<User> userTable = new TableView<>();
            ObservableList<User> userData = FXCollections.observableArrayList();

            TableColumn<User, String> usernameCol = new TableColumn<>("Username");
            usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));

            userTable.getColumns().add(usernameCol);
            userTable.setItems(userData);

            Button refreshButton = new Button("Refresh Users");
            Button resetPasswordButton = new Button("Reset Selected User's Password");

            refreshButton.setOnAction(e -> {
                clientInstance.requestAllUsers(users -> {
                    Platform.runLater(() -> {
                        userData.clear();
                        userData.addAll(users);
                    });
                });
            });

            resetPasswordButton.setOnAction(e -> {
                User selectedUser = userTable.getSelectionModel().getSelectedItem();
                if (selectedUser == null) {
                    showAlert("fail", "No Selection", "Please select a user.");
                    return;
                }

                TextInputDialog dialog = new TextInputDialog();
                dialog.setTitle("Reset Password");
                dialog.setHeaderText("Reset password for: " + selectedUser.getUsername());
                dialog.setContentText("Enter new password:");

                dialog.showAndWait().ifPresent(newPassword -> {
                    if (newPassword.trim().isEmpty()) {
                        showAlert("fail", "Error", "Password cannot be empty.");
                        return;
                    }
                    clientInstance.requestPasswordReset(selectedUser.getUsername(), newPassword.trim(), success -> {
                        Platform.runLater(() -> {
                            if (success) {
                                showAlert("success", "Success", "Password reset successfully.");
                            } else {
                                showAlert("fail", "Failure", "Password reset failed.");
                            }
                        });
                    });
                });
            });

            HBox buttonBar = new HBox(10, refreshButton, resetPasswordButton);
            layout.getChildren().addAll(titleLabel, userTable, buttonBar);

            Scene scene = new Scene(layout, 400, 500);
            librarianStage.setScene(scene);
            librarianStage.setTitle("Librarian Panel");
            librarianStage.show();
    }


    private void showItemDetails(Item item) {
        Stage detailStage = new Stage();
        VBox layout = new VBox();
        layout.setSpacing(10);
        layout.setPadding(new Insets(10));
    
        Label titleLabel = new Label("Title: " + item.getTitle());
        Label typeLabel = new Label("Type: " + item.getType());
        Label summaryLabel = new Label("Summary: ");
        
        ImageView imageView = new ImageView();
        imageView.setFitWidth(200);
        imageView.setFitHeight(300);
        imageView.setPreserveRatio(true);
    
        try {
            System.out.println(item.getImagePath());
            if (item.getImagePath() != null) {
                imageView.setImage(new javafx.scene.image.Image(getClass().getResourceAsStream("/images/" + item.getImagePath())));
            }
        } catch (Exception e) {
            System.out.println("Can't load image");
        }

        Button addReview = new Button("Add Review");
        addReview.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog(); // Flow of adding reviews
            dialog.setTitle("Add Review");
            dialog.setHeaderText(null); // No big header text
            dialog.setContentText("Enter stars (1-5):");
        
            dialog.showAndWait().ifPresent(input -> {
                try {
                    int stars = Integer.parseInt(input.trim());
                    if (stars >= 1 && stars <= 5) {
                        clientInstance.requestAddReview(item.getType(), item.getTitle(), stars);
                        System.out.println("Sent review request: " + stars + " stars for " + item.getTitle());
                        showAlert("success","Review Submitted" ,"Your review was submitted!");
                    } else {
                        showAlert("fail", "Invalid Input","Please enter a number between 1 and 5.");
                    }
                } catch (NumberFormatException ex) {
                    showAlert("fail", "Invalid Input","Please enter a valid number.");
                }
            });
        });
        
    
        layout.getChildren().addAll(titleLabel, typeLabel, summaryLabel, imageView, addReview);
    
        Scene scene = new Scene(layout, 300, 500);
        detailStage.setScene(scene);
        detailStage.setTitle(item.getTitle() + " Details");
        detailStage.show();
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
            ClientUI.instance.showMyItems(userCatalog);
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
        if (instance != null) { // Understand the use of this instance and why to use it 
            instance.updateUserCatalog(catalog);
        }
    }
}

