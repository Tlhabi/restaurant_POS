package com.example.foodrestaurantsystem;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.BorderPane;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MainController {

    // declaring variables
    @FXML private Label categoryTitle;
    @FXML private VBox dinnerPanel;
    @FXML private VBox dessertPanel;
    @FXML private VBox drinksPanel;

    @FXML private CheckBox dinner1, dinner2, dinner3;
    @FXML private ToggleGroup dessertGroup;
    @FXML private RadioButton dessertRadio1, dessertRadio2, dessertRadio3;

    // drinks variables
    @FXML private Label selectedDrinkLabel;
    @FXML private Label drinkPriceLabel;
    private String selectedDrink = "";
    private double drinkPrice = 0.0;

    @FXML private ListView<String> orderList;
    @FXML private Label subtotalLabel, taxLabel, totalLabel, changeLabel, timeLabel;
    @FXML private TextField cashField;

    private ObservableList<String> items = FXCollections.observableArrayList();
    private double total = 0.0;

    @FXML
    public void initialize() {
        orderList.setItems(items);
        updateTime();

        // Update time every second
        Thread timer = new Thread(() -> {
            while (true) {
                try { Thread.sleep(1000); } catch (InterruptedException e) { break; }
                Platform.runLater(() -> updateTime());
            }
        });
        timer.setDaemon(true);
        timer.start();

        showDinner(); // start with dinner
    }

    private void updateTime() {
        timeLabel.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    // categories
    @FXML private void showDinner() {
        dinnerPanel.setVisible(true); dinnerPanel.setManaged(true);
        dessertPanel.setVisible(false); dessertPanel.setManaged(false);
        drinksPanel.setVisible(false); drinksPanel.setManaged(false);
        categoryTitle.setText("DINNER");
    }

    @FXML private void showDessert() {
        dinnerPanel.setVisible(false); dinnerPanel.setManaged(false);
        dessertPanel.setVisible(true); dessertPanel.setManaged(true);
        drinksPanel.setVisible(false); drinksPanel.setManaged(false);
        categoryTitle.setText("DESSERT");
    }

    @FXML private void showDrinks() {
        dinnerPanel.setVisible(false); dinnerPanel.setManaged(false);
        dessertPanel.setVisible(false); dessertPanel.setManaged(false);
        drinksPanel.setVisible(true); drinksPanel.setManaged(true);
        categoryTitle.setText("DRINKS");
    }

    @FXML
    private void updateTotal() {
        total = 0.0;
        items.clear();

        // Dinner
        if (dinner1 != null && dinner1.isSelected()) {
            items.add("Pap, Chakalaka & Grilled Chicken - R50.00");
            total += 50;
        }
        if (dinner2 != null && dinner2.isSelected()) {
            items.add("Rice, Coleslaw and Beef stew - R65.00");
            total += 65;
        }
        if (dinner3 != null && dinner3.isSelected()) {
            items.add("Bread and Bean Soup - R15.00");
            total += 15;
        }

        // Dessert
        if (dessertRadio1 != null && dessertRadio1.isSelected()) {
            items.add("Chocolate Cake Slice - R25.50");
            total += 25.5;
        }
        if (dessertRadio2 != null && dessertRadio2.isSelected()) {
            items.add("Ice Cream (2 scoops)- R23.00");
            total += 23;
        }
        if (dessertRadio3 != null && dessertRadio3.isSelected()) {
            items.add("Malva Pudding - R50.00");
            total += 50;
        }

        // Drink from MenuButton
        if (!selectedDrink.isEmpty()) {
            items.add(selectedDrink + " - R" + String.format("%.2f", drinkPrice));
            total += drinkPrice;
        }

        // Calculate tax and totals
        double tax = total * 0.08;
        double totalWithTax = total + tax;

        // Update labels
        subtotalLabel.setText(String.format("R%.2f", total));
        taxLabel.setText(String.format("R%.2f", tax));
        totalLabel.setText(String.format("R%.2f", totalWithTax));
    }

    // ========== DRINK SELECTION METHODS ==========
    @FXML
    private void selectCoke() {
        selectedDrink = "Coke 330ml";
        drinkPrice = 16;
        selectedDrinkLabel.setText("Selected: Coke - R16.00");
        drinkPriceLabel.setText("+ R16.00 added to order");
        updateTotal();
    }

    @FXML
    private void selectJuice() {
        selectedDrink = "Juice (Rhodes) 330ml";
        drinkPrice = 18;
        selectedDrinkLabel.setText("Selected: Juice (Rhodes) 330ml - R18.00");
        drinkPriceLabel.setText("+ R18.00 added to order");
        updateTotal();
    }

    @FXML
    private void selectCoffee() {
        selectedDrink = "Douwe Egberts Coffee";
        drinkPrice = 38;
        selectedDrinkLabel.setText("Selected: Douwe Egberts Coffee - R38.00");
        drinkPriceLabel.setText("+ R38.00 added to order");
        updateTotal();
    }

    @FXML
    private void selectWater() {
        selectedDrink = "aQuelle Water 500ml";
        drinkPrice = 8;
        selectedDrinkLabel.setText("Selected: aQuelle Water 500ml - R8.00");
        drinkPriceLabel.setText("+ R8.00 added to order");
        updateTotal();
    }

    @FXML
    private void calculateChange() {
        try {
            String cashText = cashField.getText();
            if (cashText.isEmpty()) {
                changeLabel.setText("Enter amount!");
                return;
            }

            double cash = Double.parseDouble(cashText);
            double totalWithTax = total + (total * 0.08);

            if (cash < totalWithTax) {
                changeLabel.setText("Insufficient!");
                return;
            }

            double change = cash - totalWithTax;
            changeLabel.setText(String.format("Change: R%.2f", change));

        } catch (NumberFormatException e) {
            changeLabel.setText("Invalid amount");
        }
    }

    @FXML
    private void completeSale() {
        calculateChange();

        double cash = 0, change = 0, tax = total * 0.08, totalWithTax = total + tax;
        try {
            cash = Double.parseDouble(cashField.getText());
            change = cash - totalWithTax;
        } catch (Exception e) {}

        // Build items string
        StringBuilder itemsStr = new StringBuilder();
        for (String item : items) {
            itemsStr.append(item).append(", ");
        }

        // Save to notepad
        try (PrintWriter out = new PrintWriter(new FileWriter("transactions.txt", true))) {
            out.println("TIME: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            out.println("ITEMS: " + itemsStr.toString());
            out.printf("SUBTOTAL: R%.2f, TAX: R%.2f, TOTAL: R%.2f%n", total, tax, totalWithTax);
            out.printf("CASH: R%.2f, CHANGE: R%.2f%n", cash, change);
            out.println("------------------------");
        } catch (IOException e) {
            System.out.println("Error saving: " + e.getMessage());
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Sale Complete");
        alert.setHeaderText(null);
        alert.setContentText("Transaction saved!");
        alert.showAndWait();

        resetOrder();
    }

    @FXML
    private void resetOrder() {
        // Clear dinner
        if (dinner1 != null) dinner1.setSelected(false);
        if (dinner2 != null) dinner2.setSelected(false);
        if (dinner3 != null) dinner3.setSelected(false);

        // Clear dessert
        if (dessertGroup != null) dessertGroup.selectToggle(null);

        // Clear drink
        selectedDrink = "";
        drinkPrice = 0.0;
        if (selectedDrinkLabel != null) selectedDrinkLabel.setText("No drink selected");
        if (drinkPriceLabel != null) drinkPriceLabel.setText("");

        // Clear items and totals
        items.clear();
        total = 0;
        subtotalLabel.setText("R0.00");
        taxLabel.setText("R0.00");
        totalLabel.setText("R0.00");

        // Clear cash and change
        cashField.clear();
        changeLabel.setText("Change: R0.00");

        // Go back to dinner
        showDinner();
    }

    @FXML
    private void exitApp() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Exit");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to exit?");

        if (alert.showAndWait().get() == ButtonType.OK) {
            Platform.exit();
        }
    }
}