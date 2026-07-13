package com.hotel.controller;

import com.hotel.data.DataHandler;
import com.hotel.model.Customer;
import com.hotel.model.Room;
import com.hotel.service.HotelService;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

public class HotelController {
    private final DataHandler dataHandler;
    private final HotelService hotelService;

    public HotelController(DataHandler dataHandler, HotelService hotelService) {
        this.dataHandler = dataHandler;
        this.hotelService = hotelService;
    }

    public TabPane getView() {
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab roomManagementTab = new Tab("Room Management", createRoomManagementSection());
        Tab bookingCheckoutTab = new Tab("Booking & Checkout", createBookingCheckoutSection());
        Tab roomStatusTab = new Tab("Room Status", createRoomStatusSection());

        tabPane.getTabs().addAll(roomManagementTab, bookingCheckoutTab, roomStatusTab);
        return tabPane;
    }

    private VBox createRoomManagementSection() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        
        Label title = new Label("Add New Room");
        title.getStyleClass().add("header-label");

        HBox inputForm = new HBox(10);
        TextField tfRoomNumber = new TextField();
        tfRoomNumber.setPromptText("Room Number");
        
        ComboBox<String> cbType = new ComboBox<>();
        cbType.getItems().addAll("Single", "Double", "Suite");
        cbType.setPromptText("Room Type");
        
        TextField tfPrice = new TextField();
        tfPrice.setPromptText("Price");

        Button btnAdd = new Button("Add Room");
        btnAdd.getStyleClass().add("primary-button");

        inputForm.getChildren().addAll(tfRoomNumber, cbType, tfPrice, btnAdd);

        TableView<Room> table = new TableView<>();
        TableColumn<Room, String> colNumber = new TableColumn<>("Room Number");
        colNumber.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        TableColumn<Room, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        TableColumn<Room, Double> colPrice = new TableColumn<>("Price");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));

        table.getColumns().addAll(colNumber, colType, colPrice);
        table.setItems(dataHandler.getRooms());
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Label lblMessage = new Label();
        lblMessage.getStyleClass().add("success-label");
        lblMessage.setOpacity(0);

        btnAdd.setOnAction(e -> {
            try {
                String num = tfRoomNumber.getText();
                String type = cbType.getValue();
                double price = Double.parseDouble(tfPrice.getText());

                if (num.isEmpty() || type == null) throw new IllegalArgumentException("Empty fields");

                dataHandler.addRoom(new Room(num, type, price));
                tfRoomNumber.clear();
                cbType.setValue(null);
                tfPrice.clear();
                
                showSuccessMessage(lblMessage, "Room Added Successfully!", Color.GREEN);
            } catch (Exception ex) {
                showSuccessMessage(lblMessage, "Invalid input! check fields.", Color.RED);
            }
        });

        layout.getChildren().addAll(title, inputForm, lblMessage, new Label("All Rooms:"), table);
        return layout;
    }

    private VBox createBookingCheckoutSection() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(20));

        Label title = new Label("Book or Checkout Room");
        title.getStyleClass().add("header-label");

        HBox selectRoomBox = new HBox(10);
        ComboBox<Room> cbRooms = new ComboBox<>();
        cbRooms.setItems(dataHandler.getRooms());
        cbRooms.setPromptText("Select Room");
        selectRoomBox.getChildren().add(cbRooms);

        // Booking fields
        VBox bookingForm = new VBox(10);
        TextField tfCustomerName = new TextField();
        tfCustomerName.setPromptText("Customer Name");
        TextField tfCustomerPhone = new TextField();
        tfCustomerPhone.setPromptText("Customer Phone");
        
        HBox extrasBox = new HBox(15);
        CheckBox chkWifi = new CheckBox("Add WiFi ($10/day)");
        CheckBox chkBreakfast = new CheckBox("Add Breakfast ($15/day)");
        extrasBox.getChildren().addAll(chkWifi, chkBreakfast);
        
        bookingForm.getChildren().addAll(new Label("Booking Details:"), tfCustomerName, tfCustomerPhone, extrasBox);

        HBox actionBox = new HBox(10);
        Button btnBook = new Button("Book");
        Button btnCheckout = new Button("Checkout");
        Button btnFree = new Button("Free Room");
        btnBook.getStyleClass().add("primary-button");
        btnCheckout.getStyleClass().add("secondary-button");
        btnFree.getStyleClass().add("secondary-button");
        
        TextField tfDays = new TextField();
        tfDays.setPromptText("Days Billed for Checkout");

        actionBox.getChildren().addAll(btnBook, tfDays, btnCheckout, btnFree);

        Label lblMessage = new Label();
        lblMessage.getStyleClass().add("success-label");
        lblMessage.setOpacity(0);

        btnBook.setOnAction(e -> {
            Room selected = cbRooms.getValue();
            if (selected != null) {
                String cName = tfCustomerName.getText();
                String cPhone = tfCustomerPhone.getText();
                
                if (cName.trim().isEmpty() || cPhone.trim().isEmpty()) {
                    showSuccessMessage(lblMessage, "Please fill out customer details!", Color.RED);
                    return;
                }
                
                if (!cPhone.trim().matches("\\d{10}")) {
                    showSuccessMessage(lblMessage, "Phone number must be exactly 10 digits!", Color.RED);
                    return;
                }

                Customer customer = new Customer(cName, cPhone);
                boolean usesWifi = chkWifi.isSelected();
                boolean usesBreakfast = chkBreakfast.isSelected();

                if (hotelService.bookRoom(selected, customer, usesWifi, usesBreakfast)) {
                    showSuccessMessage(lblMessage, "Room " + selected.getRoomNumber() + " successfully booked!", Color.GREEN);
                    cbRooms.getSelectionModel().clearSelection();
                    tfCustomerName.clear();
                    tfCustomerPhone.clear();
                    chkWifi.setSelected(false);
                    chkBreakfast.setSelected(false);
                } else {
                    showSuccessMessage(lblMessage, "Room is already occupied!", Color.RED);
                }
            } else {
                showSuccessMessage(lblMessage, "Please select a room first.", Color.RED);
            }
        });

        btnCheckout.setOnAction(e -> {
            Room selected = cbRooms.getValue();
            if (selected != null && selected.isOccupied()) {
                try {
                    int days = Integer.parseInt(tfDays.getText());
                    Customer cust = selected.getCurrentCustomer();
                    String custName = cust != null ? cust.getName() : "Guest";
                    
                    double bill = hotelService.checkoutRoom(selected, days);
                    showSuccessMessage(lblMessage, custName + " Checked out! Total Bill: $" + bill, Color.GREEN);
                    
                    cbRooms.getSelectionModel().clearSelection();
                    tfDays.clear();
                } catch (NumberFormatException ex) {
                    showSuccessMessage(lblMessage, "Enter valid days for billing!", Color.RED);
                }
            } else if (selected != null) {
                showSuccessMessage(lblMessage, "Room is not currently occupied!", Color.RED);
            } else {
                showSuccessMessage(lblMessage, "Please select a room first.", Color.RED);
            }
        });

        btnFree.setOnAction(e -> {
            Room selected = cbRooms.getValue();
            if (selected != null && selected.isOccupied()) {
                hotelService.freeRoom(selected);
                showSuccessMessage(lblMessage, "Room " + selected.getRoomNumber() + " has been forcefully freed/cancelled!", Color.GREEN);
                cbRooms.getSelectionModel().clearSelection();
                tfDays.clear();
            } else if (selected != null) {
                showSuccessMessage(lblMessage, "Room is already vacant!", Color.RED);
            } else {
                showSuccessMessage(lblMessage, "Please select a room first.", Color.RED);
            }
        });

        layout.getChildren().addAll(title, selectRoomBox, bookingForm, actionBox, lblMessage);
        return layout;
    }

    private ScrollPane createRoomStatusSection() {
        FlowPane flowPane = new FlowPane();
        flowPane.setPadding(new Insets(20));
        flowPane.setHgap(15);
        flowPane.setVgap(15);

        renderRoomCards(flowPane);

        dataHandler.getRooms().addListener((javafx.collections.ListChangeListener.Change<? extends Room> c) -> {
            renderRoomCards(flowPane);
        });

        ScrollPane scrollPane = new ScrollPane(flowPane);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color:transparent;");
        return scrollPane;
    }

    private void renderRoomCards(FlowPane flowPane) {
        flowPane.getChildren().clear();
        for (Room room : dataHandler.getRooms()) {
            StackPane card = new StackPane();
            
            Rectangle rect = new Rectangle(140, 90);
            rect.setArcWidth(10);
            rect.setArcHeight(10);
            
            Color bgColor = room.isOccupied() ? Color.TOMATO : Color.MEDIUMSEAGREEN;
            rect.setFill(bgColor);
            
            VBox textBox = new VBox(5);
            textBox.setAlignment(javafx.geometry.Pos.CENTER);
            
            Text textRoom = new Text("Room " + room.getRoomNumber());
            textRoom.setFont(Font.font("Arial", FontWeight.BOLD, 14));
            textRoom.setFill(Color.WHITE);
            
            Text textGuest = new Text(room.isOccupied() && room.getCurrentCustomer() != null ? 
                room.getCurrentCustomer().getName() : "Available");
            textGuest.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
            textGuest.setFill(Color.WHITE);
            textGuest.setTextAlignment(TextAlignment.CENTER);
            
            textBox.getChildren().addAll(textRoom, textGuest);

            card.setOnMouseClicked(e -> {
                StringBuilder details = new StringBuilder();
                details.append("Room: ").append(room.getRoomNumber()).append(" (").append(room.getType()).append(")\n");
                details.append("Price: $").append(room.getPrice()).append("/night\n");
                if (room.isOccupied() && room.getCurrentCustomer() != null) {
                    details.append("Guest: ").append(room.getCurrentCustomer().getName()).append("\n");
                    details.append("Phone: ").append(room.getCurrentCustomer().getPhone()).append("\n");
                    details.append("Extras:");
                    boolean hasExtra = false;
                    if (room.isUsesWifi()) { details.append(" WiFi"); hasExtra = true; }
                    if (room.isUsesBreakfast()) { details.append(" Breakfast"); hasExtra = true; }
                    if (!hasExtra) details.append(" None");
                } else {
                    details.append("Status: Available");
                }
                System.out.println(details.toString());
            });

            // Listener to update dynamically if status changes
            room.occupiedProperty().addListener((obs, oldVal, newVal) -> {
                rect.setFill(newVal ? Color.TOMATO : Color.MEDIUMSEAGREEN);
                textGuest.setText(newVal && room.getCurrentCustomer() != null ? room.getCurrentCustomer().getName() : "Available");
            });

            card.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 10, 0, 0, 0);");
            card.getChildren().addAll(rect, textBox);
            flowPane.getChildren().add(card);
        }
    }

    private void showSuccessMessage(Label label, String message, Color color) {
        label.setText(message);
        label.setTextFill(color);
        label.setOpacity(1);
        
        FadeTransition fadeOut = new FadeTransition(Duration.millis(1000), label);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        fadeOut.setDelay(Duration.seconds(4)); // Give it a bit more time so user reads the bill
        fadeOut.play();
    }
}
