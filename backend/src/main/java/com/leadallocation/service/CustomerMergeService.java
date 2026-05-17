package com.leadallocation.service;

import com.leadallocation.config.DataStore;
import com.leadallocation.model.Customer;
import com.leadallocation.model.Lead;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomerMergeService {

    @Autowired
    private DataStore dataStore;

    public Optional<Customer> findExistingCustomer(Lead lead) {
        String companyName = lead.getCompanyName();
        String contactPhone = lead.getContactPhone();
        String contactEmail = lead.getContactEmail();

        return dataStore.getCustomersList().stream()
                .filter(c -> isDuplicateCustomer(c, companyName, contactPhone, contactEmail))
                .findFirst();
    }

    private boolean isDuplicateCustomer(Customer customer, String companyName, String phone, String email) {
        if (companyName != null && !companyName.isEmpty() && customer.getCompanyName() != null) {
            if (companyName.equalsIgnoreCase(customer.getCompanyName())) {
                return true;
            }
        }
        if (phone != null && !phone.isEmpty() && customer.getContactPhone() != null) {
            if (phone.equals(customer.getContactPhone())) {
                return true;
            }
        }
        if (email != null && !email.isEmpty() && customer.getContactEmail() != null) {
            if (email.equalsIgnoreCase(customer.getContactEmail())) {
                return true;
            }
        }
        return false;
    }

    public Customer mergeLeadToCustomer(Lead lead, Customer customer) {
        if (!customer.getLeadIds().contains(lead.getId())) {
            customer.getLeadIds().add(lead.getId());
        }
        lead.setCustomerId(customer.getId());
        lead.setMergeFromLeadId(customer.getLeadIds().get(0));
        return customer;
    }
}