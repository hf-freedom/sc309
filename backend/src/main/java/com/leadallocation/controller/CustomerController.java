package com.leadallocation.controller;

import com.leadallocation.config.DataStore;
import com.leadallocation.model.Customer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "http://localhost:3006")
public class CustomerController {

    @Autowired
    private DataStore dataStore;

    @GetMapping
    public List<Customer> getAllCustomers() {
        return dataStore.getCustomersList();
    }

    @GetMapping("/{id}")
    public Customer getCustomerById(@PathVariable String id) {
        return dataStore.getCustomerById(id);
    }
}