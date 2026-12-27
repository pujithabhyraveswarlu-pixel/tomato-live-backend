package com.pujitha.tomato.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class EvalActorsRequest {

    @Min(value = 0, message = "Riders cannot be negative")
    private int riders;

    @Min(value = 0, message = "Restaurants cannot be negative")
    private int restaurants;

    @Min(value = 0, message = "Customers cannot be negative")
    private int customers;

    @NotNull(message = "Near location is required")
    @Valid
    private Near near;

    @Min(value = 1, message = "Rider capacity must be at least 1")
    private int rider_capacity;

    public int getRiders() {
        return riders;
    }

    public void setRiders(int riders) {
        this.riders = riders;
    }

    public int getRestaurants() {
        return restaurants;
    }

    public void setRestaurants(int restaurants) {
        this.restaurants = restaurants;
    }

    public int getCustomers() {
        return customers;
    }

    public void setCustomers(int customers) {
        this.customers = customers;
    }

    public Near getNear() {
        return near;
    }

    public void setNear(Near near) {
        this.near = near;
    }

    public int getRider_capacity() {
        return rider_capacity;
    }

    public void setRider_capacity(int rider_capacity) {
        this.rider_capacity = rider_capacity;
    }

    public static class Near {

        private double lat;
        private double lng;

        public double getLat() {
            return lat;
        }

        public void setLat(double lat) {
            this.lat = lat;
        }

        public double getLng() {
            return lng;
        }

        public void setLng(double lng) {
            this.lng = lng;
        }
    }
}