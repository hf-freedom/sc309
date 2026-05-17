package com.leadallocation.controller;

import com.leadallocation.config.DataStore;
import com.leadallocation.model.Salesperson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/salespersons")
@CrossOrigin(origins = "http://localhost:3006")
public class SalespersonController {

    @Autowired
    private DataStore dataStore;

    @GetMapping
    public List<Salesperson> getAllSalespersons() {
        return dataStore.getSalespersonsList();
    }

    @GetMapping("/{id}")
    public Salesperson getSalespersonById(@PathVariable String id) {
        return dataStore.getSalespersonById(id);
    }

    @PostMapping
    public Salesperson createSalesperson(@RequestBody Salesperson salesperson) {
        dataStore.addSalesperson(salesperson);
        return salesperson;
    }
}