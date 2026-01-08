package my.app.expensetrackerui.controllers;

import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXPasswordField;
import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import my.app.expensetrackerui.models.AuthRequest;
import my.app.expensetrackerui.services.AuthService;


public class LoginController {

    public MFXTextField usernameField;
    public MFXPasswordField passwordField;
    public MFXButton submitButton;

    public void handleLogin(ActionEvent actionEvent) {
        AuthRequest request = new AuthRequest();

        request.setUsername(usernameField.getText());
        request.setPassword(passwordField.getText());

        Stage stage = (Stage) usernameField.getScene().getWindow();
        AuthService.login(request, stage);
    }

    public void handleCreateAccount(MouseEvent mouseEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/my/app/expensetrackerui/SignupScreen.fxml"));
            Stage stage = (Stage)((Node) mouseEvent.getSource()).getScene().getWindow();
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(getClass().getResource("/my/app/expensetrackerui/css/style.css").toExternalForm());
            stage.setScene(scene);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
