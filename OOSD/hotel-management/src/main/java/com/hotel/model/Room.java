package com.hotel.model;

import javafx.beans.property.*;

public class Room {
    private final StringProperty roomNumber;
    private final StringProperty type;
    private final DoubleProperty price;
    private final BooleanProperty occupied;

    // New Properties for Booking details
    private final ObjectProperty<Customer> currentCustomer;
    private final BooleanProperty usesWifi;
    private final BooleanProperty usesBreakfast;

    public Room(String roomNumber, String type, double price) {
        this.roomNumber = new SimpleStringProperty(roomNumber);
        this.type = new SimpleStringProperty(type);
        this.price = new SimpleDoubleProperty(price);
        this.occupied = new SimpleBooleanProperty(false);
        
        this.currentCustomer = new SimpleObjectProperty<>(null);
        this.usesWifi = new SimpleBooleanProperty(false);
        this.usesBreakfast = new SimpleBooleanProperty(false);
    }

    public String getRoomNumber() { return roomNumber.get(); }
    public StringProperty roomNumberProperty() { return roomNumber; }

    public String getType() { return type.get(); }
    public StringProperty typeProperty() { return type; }

    public double getPrice() { return price.get(); }
    public DoubleProperty priceProperty() { return price; }

    public boolean isOccupied() { return occupied.get(); }
    public BooleanProperty occupiedProperty() { return occupied; }
    
    public void setOccupied(boolean occupied) { 
        this.occupied.set(occupied);
        if (!occupied) {
            // Clear details on checkout
            setCurrentCustomer(null);
            setUsesWifi(false);
            setUsesBreakfast(false);
        }
    }

    public Customer getCurrentCustomer() { return currentCustomer.get(); }
    public ObjectProperty<Customer> currentCustomerProperty() { return currentCustomer; }
    public void setCurrentCustomer(Customer currentCustomer) { this.currentCustomer.set(currentCustomer); }

    public boolean isUsesWifi() { return usesWifi.get(); }
    public BooleanProperty usesWifiProperty() { return usesWifi; }
    public void setUsesWifi(boolean usesWifi) { this.usesWifi.set(usesWifi); }

    public boolean isUsesBreakfast() { return usesBreakfast.get(); }
    public BooleanProperty usesBreakfastProperty() { return usesBreakfast; }
    public void setUsesBreakfast(boolean usesBreakfast) { this.usesBreakfast.set(usesBreakfast); }
    
    @Override
    public String toString() {
        return "Room " + getRoomNumber() + " (" + getType() + ") - $" + getPrice();
    }
}
