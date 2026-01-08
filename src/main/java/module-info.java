module my.app.expensetrackerui {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;
    requires java.net.http;
    requires static lombok;
    requires MaterialFX;
    requires java.prefs;
    requires javafx.graphics;
    requires javafx.base;
    requires java.security.sasl;


    opens my.app.expensetrackerui to javafx.fxml;
    opens my.app.expensetrackerui.controllers to javafx.fxml;
    opens my.app.expensetrackerui.models to com.google.gson;
    exports my.app.expensetrackerui;
}