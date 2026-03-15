module com.example.foodrestaurantsystem {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.foodrestaurantsystem to javafx.fxml;
    exports com.example.foodrestaurantsystem;
}