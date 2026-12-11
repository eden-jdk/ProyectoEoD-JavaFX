module finaldata {
    requires javafx.controls;
    requires javafx.fxml;

    opens finaldata to javafx.fxml;
    exports finaldata;
    exports net.datastructures;
}