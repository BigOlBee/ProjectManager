package com.unitedheavylift.project_manager.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import com.unitedheavylift.project_manager.model.Customer;
import com.unitedheavylift.project_manager.repository.ContactRepository;
import com.unitedheavylift.project_manager.repository.CustomerRepository;


/**
 * Shows the customer page (master data and contacts).
 * Access is restricted to admins and internal users in SecurityConfig
 * (/customers/**), so no further permission check is needed here.
 */
@Controller
public class CustomerController {

    private final CustomerRepository customerRepository;
    private final ContactRepository contactRepository;

    public CustomerController(CustomerRepository customerRepository,
                              ContactRepository contactRepository) {
        this.customerRepository = customerRepository;
        this.contactRepository = contactRepository;
    }

    /**
     * Displays the customer page.
     *
     * @param customerId id from the URL
     * @param model      model for the template
     * @return template name
     * @throws ResponseStatusException 404 if the customer does not exist
     */
    @GetMapping("/customers/{customerId}")
    public String showCustomer(@PathVariable Integer customerId, Model model) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

                model.addAttribute("customer", customer);
                model.addAttribute("contactRows", contactRepository.findOverviewsForCustomer(customerId));
                return "customer-detail";
    }
}
