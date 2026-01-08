package my.app.expensetrackerui.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import my.app.expensetrackerui.models.Expense;


import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.List;

public class ExpenseDataParser {

    // Create a Gson instance with the LocalDate adapter registered
    private static final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class, new LocalDateTypeAdapter())  // Register the custom LocalDate adapter
            .create();

    // Method to parse JSON response to a List of Expense objects
    public static List<Expense> parseExpenseList(String jsonResponse) {
        Type expenseListType = new TypeToken<List<Expense>>() {}.getType();
        return gson.fromJson(jsonResponse, expenseListType);
    }

    // Method to serialize a single expense object to JSON
    public static String serializeExpense(Object expense) {
        return gson.toJson(expense);  // Converts the object to JSON with LocalDate handling
    }
}