package pl.edu.vistula.crud.customer.web;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.edu.vistula.crud.customer.api.request.CustomerRequest;
import pl.edu.vistula.crud.customer.api.response.CustomerResponse;
import pl.edu.vistula.crud.customer.service.CustomerService;
import pl.edu.vistula.crud.customer.support.exception.CustomerNotFoundException;

@Controller
public class CustomerWebController {

    private final CustomerService service;

    public CustomerWebController(CustomerService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/customers";
    }

    @GetMapping("/customers")
    public String listCustomers(@RequestParam(required = false) String name, Model model) {
        model.addAttribute("customers", service.findAll(name));
        model.addAttribute("nameFilter", name == null ? "" : name);
        if (!model.containsAttribute("newCustomer")) {
            model.addAttribute("newCustomer", new CustomerRequest());
        }
        return "customers";
    }

    @PostMapping("/customers")
    public String createCustomer(
            @Valid @ModelAttribute("newCustomer") CustomerRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("customers", service.findAll(null));
            model.addAttribute("nameFilter", "");
            return "customers";
        }
        service.create(request);
        redirectAttributes.addFlashAttribute("successMessage", "Customer added successfully.");
        return "redirect:/customers";
    }

    @GetMapping("/customers/{id}/edit")
    public String editCustomerForm(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            CustomerResponse customer = service.findById(id);
            CustomerRequest form = new CustomerRequest(
                    customer.firstName(),
                    customer.lastName(),
                    customer.email()
            );
            model.addAttribute("customerId", id);
            model.addAttribute("customerForm", form);
            return "customer-form";
        } catch (CustomerNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/customers";
        }
    }

    @PostMapping("/customers/{id}")
    public String updateCustomer(
            @PathVariable Long id,
            @Valid @ModelAttribute("customerForm") CustomerRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("customerId", id);
            return "customer-form";
        }
        try {
            service.updateFields(id, request);
            redirectAttributes.addFlashAttribute("successMessage", "Customer updated successfully.");
        } catch (CustomerNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/customers";
    }

    @PostMapping("/customers/{id}/delete")
    public String deleteCustomer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            service.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Customer deleted.");
        } catch (CustomerNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/customers";
    }
}
