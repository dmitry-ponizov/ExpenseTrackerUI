package my.app.expensetrackerui.services;


import com.google.gson.Gson;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.stage.Stage;
import my.app.expensetrackerui.models.AuthRequest;
import my.app.expensetrackerui.models.AuthResponse;
import my.app.expensetrackerui.utils.HttpClientUtil;
import my.app.expensetrackerui.utils.JwtStorageUtil;

import java.io.IOException;
import java.net.http.HttpResponse;

public class AuthService {
    private static final String BASE_URL = "http://localhost:8080";
    private static final Gson gson = new Gson();


    public static void singup(AuthRequest request, Stage stage) {
        new Thread(() -> {
            try {
                String url = BASE_URL + "/signup";
                String jsonBody = gson.toJson(request);
                HttpResponse<String> response = HttpClientUtil.sendPostRequest(url, jsonBody);
                AuthResponse authResponse = gson.fromJson(response.body(), AuthResponse.class);
                System.out.println(authResponse.getMessage());
                if("success".equals(authResponse.getMessage())) {
                    JwtStorageUtil.saveToken(authResponse.getToken());
                    Platform.runLater(()-> navigateToLoadingScreen(stage));
                } else {
                    System.out.println("Registration failed: " + authResponse.getMessage());
                }
            } catch (IOException | InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private static void navigateToLoadingScreen(Stage stage) {
        try {
            FXMLLoader loader = new FXMLLoader(AuthService.class.getResource("/my/app/expensetrackerui/LoadingScreen.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(AuthService.class.getResource("/my/app/expensetrackerui/css/style.css").toExternalForm());
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void login(AuthRequest request, Stage stage) {
        new Thread(() -> {
            try {
                String url = BASE_URL + "/login";
                String jsonBody = gson.toJson(request);
                HttpResponse<String> response = HttpClientUtil.sendPostRequest(url, jsonBody);
                AuthResponse authResponse = gson.fromJson(response.body(), AuthResponse.class);
                System.out.println(authResponse.getMessage());
                if("success".equals(authResponse.getMessage())) {
                    JwtStorageUtil.saveToken(authResponse.getToken());
                    Platform.runLater(()-> navigateToLoadingScreen(stage));
                } else {
                    System.out.println("Registration failed: " + authResponse.getMessage());
                }
            } catch (IOException | InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private static void navigateToMainScreen(Stage stage) {
        try {
            FXMLLoader loader = new FXMLLoader(AuthService.class.getResource("/com/tutorialseu/expensetrackerui/views/MainScreen.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(AuthService.class.getResource("/com/tutorialseu/expensetrackerui/css/main_screen.css").toExternalForm());
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
