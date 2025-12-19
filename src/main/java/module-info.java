module ababko.commanderchess {
    requires javafx.controls;
    requires javafx.fxml;


    opens ababko.commanderchess to javafx.fxml;
    exports ababko.commanderchess;
    exports ababko.commanderchess.movement_input;
    opens ababko.commanderchess.movement_input to javafx.fxml;
}