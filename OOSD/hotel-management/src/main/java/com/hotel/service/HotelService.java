package com.hotel.service;

import com.hotel.model.Customer;
import com.hotel.model.Room;

public class HotelService {

    private static final double WIFI_PRICE_PER_DAY = 10.0;
    private static final double BREAKFAST_PRICE_PER_DAY = 15.0;

    public HotelService() {
    }

    public boolean bookRoom(Room room, Customer customer, boolean wifi, boolean breakfast) {
        if (!room.isOccupied()) {
            room.setCurrentCustomer(customer);
            room.setUsesWifi(wifi);
            room.setUsesBreakfast(breakfast);
            room.setOccupied(true);
            return true;
        }
        return false;
    }

    public double checkoutRoom(Room room, int days) {
        if (room.isOccupied()) {
            double totalBill = calculateBill(room, days);
            room.setOccupied(false); // This also clears customer/extras via property setter logic in Room
            return totalBill;
        }
        return 0.0;
    }

    public boolean freeRoom(Room room) {
        if (room.isOccupied()) {
            room.setOccupied(false);
            return true;
        }
        return false;
    }

    private double calculateBill(Room room, int days) {
        double total = room.getPrice() * days;
        if (room.isUsesWifi()) {
            total += (WIFI_PRICE_PER_DAY * days);
        }
        if (room.isUsesBreakfast()) {
            total += (BREAKFAST_PRICE_PER_DAY * days);
        }
        return total;
    }
}
