package com.dms.api.controller;

import com.dms.api.model.*;
import com.dms.api.repo.*;
import com.dms.api.service.AuditService;
import java.security.Principal;
import java.util.Comparator;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/dealer")
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('DEALER','ADMIN')")
@SuppressWarnings("null")
public class DealerController {

    private final EmployeeRepository employeeRepository;
    private final LeadRepository leadRepository;
    private final LeadAssignmentRepository leadAssignmentRepository;
    private final DealerRepository dealerRepository;
    private final VehicleRepository vehicleRepository;
    private final DiscountRuleRepository discountRuleRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public DealerController(EmployeeRepository employeeRepository,
                            LeadRepository leadRepository,
                            LeadAssignmentRepository leadAssignmentRepository,
                            DealerRepository dealerRepository,
                            VehicleRepository vehicleRepository,
                            DiscountRuleRepository discountRuleRepository,
                            UserRepository userRepository,
                            AuditService auditService) {
        this.employeeRepository = employeeRepository;
        this.leadRepository = leadRepository;
        this.leadAssignmentRepository = leadAssignmentRepository;
        this.dealerRepository = dealerRepository;
        this.vehicleRepository = vehicleRepository;
        this.discountRuleRepository = discountRuleRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    @GetMapping("/employees")
    public List<Employee> employees(@RequestParam(required = false) Long dealerId) {
        if (dealerId != null) return employeeRepository.findByDealerId(dealerId);
        return employeeRepository.findAll();
    }

    @GetMapping("/leads")
    public List<Lead> leads(@RequestParam(required = false) Long dealerId) {
        if (dealerId != null) return leadRepository.findByDealerId(dealerId);
        return leadRepository.findAll();
    }

    @PostMapping("/assign-lead")
    public Lead assignLead(@RequestParam Long leadId, @RequestParam Long dealerId, Principal principal) {
        Lead lead = leadRepository.findById(leadId).orElseThrow();
        Dealer dealer = dealerRepository.findById(dealerId).orElseThrow();
        List<Employee> employees = employeeRepository.findByDealerId(dealerId);
        if (employees.isEmpty()) throw new IllegalStateException("No employees in dealer");

        Employee chosen;
        if ("FIFO".equalsIgnoreCase(dealer.getAssignmentMode())) {
            chosen = employees.stream().min(Comparator.comparing(Employee::getId)).orElseThrow();
        } else {
            int idx = Math.toIntExact(dealer.getRoundRobinCursor() % employees.size());
            chosen = employees.get(idx);
            dealer.setRoundRobinCursor(dealer.getRoundRobinCursor() + 1);
            dealerRepository.save(dealer);
        }

        lead.setDealerId(dealerId);
        lead.setEmployeeId(chosen.getId());
        Lead saved = leadRepository.save(lead);

        LeadAssignment la = new LeadAssignment();
        la.setLeadId(saved.getId());
        la.setEmployeeId(chosen.getId());
        leadAssignmentRepository.save(la);

        auditService.log(currentUserId(principal), "ASSIGN", "Lead", String.valueOf(saved.getId()), "assigned to employee " + chosen.getId());
        return saved;
    }

    @GetMapping("/vehicles")
    public List<Vehicle> vehicles(@RequestParam(required = false) Long dealerId) {
        if (dealerId != null) return vehicleRepository.findByDealerId(dealerId);
        return vehicleRepository.findAll();
    }

    @PostMapping("/vehicles")
    public Vehicle saveVehicle(@RequestBody Vehicle vehicle, Principal principal) {
        Vehicle saved = vehicleRepository.save(vehicle);
        auditService.log(currentUserId(principal), "UPSERT", "Vehicle", String.valueOf(saved.getId()), "dealer vehicle update");
        return saved;
    }

    @GetMapping("/discounts")
    public List<DiscountRule> discounts(@RequestParam(required = false) Long dealerId) {
        if (dealerId != null) return discountRuleRepository.findByDealerId(dealerId);
        return discountRuleRepository.findAll();
    }

    @PostMapping("/discounts")
    public DiscountRule saveDiscount(@RequestBody DiscountRule discountRule, Principal principal) {
        DiscountRule saved = discountRuleRepository.save(discountRule);
        auditService.log(currentUserId(principal), "UPSERT", "Discount", String.valueOf(saved.getId()), "dealer discount update");
        return saved;
    }

    private Long currentUserId(Principal principal) {
        if (principal == null) return null;
        return userRepository.findByEmail(principal.getName()).map(User::getId).orElse(null);
    }
}
