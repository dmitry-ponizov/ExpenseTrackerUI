package my.app.expensetrackerui.controllers;

import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Callback;
import my.app.expensetrackerui.models.Expense;
import my.app.expensetrackerui.models.ExpenseData;
import my.app.expensetrackerui.utils.ExpenseDataParser;
import my.app.expensetrackerui.utils.HttpClientUtil;
import my.app.expensetrackerui.utils.JwtStorageUtil;

import javax.security.sasl.AuthenticationException;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class MainScreenController {

    @FXML
    private DatePicker datePicker;

    @FXML
    private MFXButton addExpenseButton;

    @FXML
    private MFXButton viewMonthlyStatsButton;

    @FXML
    private MFXButton logoutButton;

    @FXML
    private TableView<Expense> expenseTable;

    @FXML
    private TableColumn<Expense, String> categoryColumn;

    @FXML
    private TableColumn<Expense, String> descriptionColumn;

    @FXML
    private TableColumn<Expense, Double> amountColumn;

    @FXML
    private TableColumn<Expense, LocalDate> dateColumn;

    @FXML
    private TableColumn<Expense, Void> editColumn;

    @FXML
    private TableColumn<Expense, Void> deleteColumn;

    @FXML
    public void initialize() {
        // Set today's date in the DatePicker
        LocalDate currentDate = LocalDate.now();
        datePicker.setValue(currentDate);

        expenseTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS );

        // Initialize the table columns and bind them to the Expense class fields
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("note"));
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));

        // Add Edit and Delete buttons in each row
        addEditButtonToTable();
        addDeleteButtonToTable();

        expenseTable.getColumns().add(categoryColumn);
        expenseTable.getColumns().add(descriptionColumn);
        expenseTable.getColumns().add(amountColumn);
        expenseTable.getColumns().add(dateColumn);
        expenseTable.getColumns().add(editColumn);
        expenseTable.getColumns().add(deleteColumn);

        // Fetch expenses for the current date
        fetchExpensesByDate(currentDate.toString());

        // Event listener for when the user changes the date in the DatePicker
        datePicker.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                fetchExpensesByDate(newValue.toString());
            }
        });
    }

    // Fetch expenses by date from the API
    private void fetchExpensesByDate(String date) {
        String formattedDate = date;  // Ensure the date is in yyyy-MM-dd format
        String token = JwtStorageUtil.getToken();

        if (token == null || token.isEmpty()) {
            System.out.println("No token found. User is not authenticated.");
            return;
        }

        String path = "/expenses/day/" + formattedDate;

        // Call the HttpClientUtil to fetch expenses by date
        try {
            String response = HttpClientUtil.sendGetRequestWithToken(path, token);

            System.out.println(response);

            // Parse the JSON response and convert it to a list of expenses
            List<Expense> expenses = ExpenseDataParser.parseExpenseList(response);

            // Clear the current table data
            expenseTable.getItems().clear();

            // Add the fetched expenses to the table
            expenseTable.getItems().addAll(expenses);

        } catch (AuthenticationException e) {
            handleAuthenticationFailure();
        }
        catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }



    // Adding Edit button in each row
    private void addEditButtonToTable() {
        Callback<TableColumn<Expense, Void>, TableCell<Expense, Void>> cellFactory = param -> new TableCell<Expense, Void>() {
            private final MFXButton btn = new MFXButton("Edit");

            {
                btn.setOnAction(event -> {
                    Expense expense = getTableView().getItems().get(getIndex());
                    System.out.println("Editing: " + expense.getNote());
                    // Add your edit logic here
                });
                btn.getStyleClass().add("outlined-button");
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(btn);
                }
            }
        };
        editColumn.setCellFactory(cellFactory);
    }

    // Adding Delete button in each row
    private void addDeleteButtonToTable() {
        Callback<TableColumn<Expense, Void>, TableCell<Expense, Void>> cellFactory = param -> new TableCell<Expense, Void>() {
            private final MFXButton btn = new MFXButton("Delete");

            {
                btn.setOnAction(event -> {
                    Expense expense = getTableView().getItems().get(getIndex());
                    System.out.println("Deleting: " + expense.getNote());
                    // Add your delete logic here
                });
                btn.getStyleClass().add("outlined-button");
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(btn);
                }
            }
        };
        deleteColumn.setCellFactory(cellFactory);
    }

    @FXML
    private void handleLogout() {
        // Clear the JWT token from storage
        JwtStorageUtil.clearToken();

        // Navigate back to the login screen
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/my/app/expensetrackerui/LoginScreen.fxml"));
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            Scene loginScene = new Scene(loader.load());

            // Load the CSS file
            loginScene.getStylesheets().add(getClass().getResource("/my/app/expensetrackerui/css/style.css").toExternalForm());

            stage.setScene(loginScene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Handle the scenario when authentication fails (403 error)
    private void handleAuthenticationFailure() {
        // Show an alert dialog to the user
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Session Expired");
        alert.setHeaderText(null);
        alert.setContentText("Your session has expired. Please log in again.");

        // Add a listener for the OK button on the alert dialog
        alert.setOnHidden(evt -> redirectToLogin());

        alert.showAndWait();
    }

    private void redirectToLogin() {
        try {
            JwtStorageUtil.clearToken();  // Clear the expired token

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/my/app/expensetrackerui/LoginScreen.fxml"));
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            Scene loginScene = new Scene(loader.load());

            // Load the CSS file
            loginScene.getStylesheets().add(getClass().getResource("/my/app/expensetrackerui/css/style.css").toExternalForm());

            stage.setScene(loginScene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void handleAddExpense() {
        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/my/app/expensetrackerui/ExpenseScreen.fxml"));
            VBox expensePane = loader.load();

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            Scene scene = new Scene(expensePane);

            // Load the CSS file for the screen
            scene.getStylesheets().add(getClass().getResource("/my/app/expensetrackerui/css/expense_screen.css").toExternalForm());

            stage.setScene(scene);
            stage.setTitle("Add Expense");

            // Set the window to be non-resizable
            stage.setWidth(600);
            stage.setResizable(false);
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @FXML
    private void handleViewMonthlyStats() {
        // Logic for viewing monthly statistics
    }
}