module finaldata {
    requires javafx.controls;
    requires javafx.fxml;

    opens finaldata to javafx.fxml;
    opens finaldata.controllers to javafx.fxml;

    exports finaldata;
    exports finaldata.controllers;
    exports finaldata.services;
    exports net.datastructures;
    exports dsaj.sorting;
}