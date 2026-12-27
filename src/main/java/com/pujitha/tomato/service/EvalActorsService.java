package com.pujitha.tomato.service;

import com.pujitha.tomato.dto.*;
import com.pujitha.tomato.entity.Role;
import com.pujitha.tomato.entity.Rider;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class EvalActorsService {

    private final UserService userService;
    private final RiderService riderService;
    private final RiderLocationService riderLocationService;

    public EvalActorsService(
            UserService userService,
            RiderService riderService,
            RiderLocationService riderLocationService) {

        this.userService = userService;
        this.riderService = riderService;
        this.riderLocationService = riderLocationService;
    }

    @Transactional
    public EvalActorsResponse createActors(EvalActorsRequest request) {

        EvalActorsResponse response = new EvalActorsResponse();

        double latitude = request.getNear().getLat();
        double longitude = request.getNear().getLng();

        // Create Customers
        for (int i = 1; i <= request.getCustomers(); i++) {

            String name = "EvalCustomer" + i;

            String email = generateEmail("customer");
            String password = UUID.randomUUID().toString();

            LoginResponse login = createUser(
                    name, email, password, Role.CUSTOMER
            );

            response.getCustomers().add(
                    new EvalActorsResponse.Actor(
                            login.getUserId(),
                            name,
                            email,
                            login.getToken(),
                            Role.CUSTOMER.name()
                    )
            );
        }

        // Create Restaurants
        for (int i = 1; i <= request.getRestaurants(); i++) {

            String name = "EvalRestaurant" + i;

            String email = generateEmail("restaurant");
            String password = UUID.randomUUID().toString();

            LoginResponse login = createUser(
                    name, email, password, Role.RESTAURANT
            );

            response.getRestaurants().add(
                    new EvalActorsResponse.Actor(
                            login.getUserId(),
                            name,
                            email,
                            login.getToken(),
                            Role.RESTAURANT.name()
                    )
            );
        }

        // Create Riders
        for (int i = 1; i <= request.getRiders(); i++) {

            String name = "EvalRider" + i;

            String email = generateEmail("rider");
            String password = UUID.randomUUID().toString();

            LoginResponse login = createUser(
                    name, email, password, Role.RIDER
            );

            Rider rider = riderService.createRider(
                    name,
                    request.getRider_capacity()
            );

            RiderLocationRequest locationRequest =
                    new RiderLocationRequest();

            locationRequest.setLatitude(latitude);
            locationRequest.setLongitude(longitude);

            riderLocationService.updateLocation(
                    rider.getId(),
                    locationRequest
            );

            response.getRiders().add(
                    new EvalActorsResponse.Actor(
                            rider.getId(),
                            name,
                            email,
                            login.getToken(),
                            Role.RIDER.name()
                    )
            );
        }

        return response;
    }

    private LoginResponse createUser(
            String name,
            String email,
            String password,
            Role role) {

        RegisterRequest registerRequest = new RegisterRequest();

        registerRequest.setName(name);
        registerRequest.setEmail(email);
        registerRequest.setPassword(password);
        registerRequest.setRole(role);

        userService.register(registerRequest);

        LoginRequest loginRequest = new LoginRequest();

        loginRequest.setEmail(email);
        loginRequest.setPassword(password);

        return userService.login(loginRequest);
    }

    private String generateEmail(String role) {

        return role + "_" +
                UUID.randomUUID() +
                "@tomatolive.local";
    }
}