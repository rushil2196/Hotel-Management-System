package com.hotel.data;

import com.hotel.model.Room;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class DataHandler {
    private final ObservableList<Room> rooms;

    public DataHandler() {
        rooms = FXCollections.observableArrayList();
        // Load some dummy data for initial demonstration
        rooms.add(new Room("101", "Single", 100.0));
        rooms.add(new Room("102", "Double", 150.0));
        rooms.add(new Room("103", "Suite", 300.0));
        rooms.add(new Room("104", "Single", 100.0));
    }

    public ObservableList<Room> getRooms() {
        return rooms;
    }

    public void addRoom(Room room) {
        rooms.add(room);
    }
}
