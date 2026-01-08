package my.app.expensetrackerui.models;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class Expense {
    private int id;
    private int expenseType;  // 0 for expense, 1 for income
    private LocalDate date;
    private double amount;
    private String category;
    private String account;
    private String note;
}