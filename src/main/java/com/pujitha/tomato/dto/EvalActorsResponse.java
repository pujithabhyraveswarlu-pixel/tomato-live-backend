package com.pujitha.tomato.dto;

import java.util.ArrayList;
import java.util.List;

public class EvalActorsResponse {

    private List<Actor> customers = new ArrayList<>();
    private List<Actor> restaurants = new ArrayList<>();
    private List<Actor> riders = new ArrayList<>();

    public List<Actor> getCustomers() {
        return customers;
    }

    public void setCustomers(List<Actor> customers) {
        this.customers = customers;
    }

    public List<Actor> getRestaurants() {
        return restaurants;
    }

    public void setRestaurants(List<Actor> restaurants) {
        this.restaurants = restaurants;
    }

    public List<Actor> getRiders() {
        return riders;
    }

    public void setRiders(List<Actor> riders) {
        this.riders = riders;
    }

    public static class Actor {

        private Long id;
        private String name;
        private String email;
        private String token;
        private String role;

        public Actor(Long id, String name, String email,
                     String token, String role) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.token = token;
            this.role = role;
        }

        public Long getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }

        public String getToken() {
            return token;
        }

        public String getRole() {
            return role;
        }
    }
}