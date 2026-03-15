package com.dms.api.controller;

import com.dms.api.model.*;
import com.dms.api.repo.*;
import com.dms.api.service.AuditService;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
@SuppressWarnings("null")
public class AdminController {

    private final DealerRepository dealerRepository;
    private final EmployeeRepository employeeRepository;
    private final LeadRepository leadRepository;
    private final UserRepository userRepository;
    private final SaleRepository saleRepository;
    private final TestDriveRepository testDriveRepository;
    private final BookingRepository bookingRepository;
    private final ActivityLogRepository activityLogRepository;
    private final AuditService auditService;

    public AdminController(DealerRepository dealerRepository,
                           EmployeeRepository employeeRepository,
                           LeadRepository leadRepository,
                           UserRepository userRepository,
                           SaleRepository saleRepository,
                           TestDriveRepository testDriveRepository,
                           BookingRepository bookingRepository,
                           ActivityLogRepository activityLogRepository,
                           AuditService auditService) {
        this.dealerRepository = dealerRepository;
        this.employeeRepository = employeeRepository;
        this.leadRepository = leadRepository;
        this.userRepository = userRepository;
        this.saleRepository = saleRepository;
        this.testDriveRepository = testDriveRepository;
        this.bookingRepository = bookingRepository;
        this.activityLogRepository = activityLogRepository;
        this.auditService = auditService;
    }

    @GetMapping("/dealers")
    public List<Dealer> dealers() { return dealerRepository.findAll(); }

    @PostMapping("/dealers")
    public Dealer createDealer(@RequestBody Dealer dealer, Principal principal) {
        Dealer saved = dealerRepository.save(dealer);
        auditService.log(currentUserId(principal), "CREATE", "Dealer", String.valueOf(saved.getId()), "admin create dealer");
        return saved;
    }

    @PutMapping("/dealers/{id}")
    public Dealer updateDealer(@PathVariable Long id, @RequestBody Dealer dealer, Principal principal) {
        dealer.setId(id);
        Dealer saved = dealerRepository.save(dealer);
        auditService.log(currentUserId(principal), "UPDATE", "Dealer", String.valueOf(saved.getId()), "admin update dealer");
        return saved;
    }

    @DeleteMapping("/dealers/{id}")
    public void deactivateDealer(@PathVariable Long id, Principal principal) {
        dealerRepository.findById(id).ifPresent(d -> {
            d.setStatus(RecordStatus.INACTIVE);
            dealerRepository.save(d);
            auditService.log(currentUserId(principal), "DEACTIVATE", "Dealer", String.valueOf(d.getId()), "admin deactivate dealer");
        });
    }

    @GetMapping("/employees")
    public List<Employee> employees() { return employeeRepository.findAll(); }

    @PostMapping("/employees")
    public Employee createEmployee(@RequestBody Employee employee, Principal principal) {
        Employee saved = employeeRepository.save(employee);
        auditService.log(currentUserId(principal), "CREATE", "Employee", String.valueOf(saved.getId()), "admin create employee");
        return saved;
    }

    @GetMapping("/leads")
    public List<Lead> leads() { return leadRepository.findAll(); }

    @PostMapping("/leads")
    public Lead createLead(@RequestBody Lead lead, Principal principal) {
        Lead saved = leadRepository.save(lead);
        auditService.log(currentUserId(principal), "CREATE", "Lead", String.valueOf(saved.getId()), "admin create lead");
        return saved;
    }

    @GetMapping("/reports")
    public Map<String, Object> reports() {
        Map<String, Object> m = new LinkedHashMap<>();
        long totalLeads = leadRepository.count();
        long wonLeads = leadRepository.findAll().stream().filter(l -> l.getStage() == PipelineStage.WON).count();
        BigDecimal revenue = saleRepository.findAll().stream().map(Sale::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
        m.put("totalDealers", dealerRepository.count());
        m.put("totalEmployees", employeeRepository.count());
        m.put("totalLeads", totalLeads);
        m.put("leadConversionRate", totalLeads == 0 ? 0.0 : (wonLeads * 100.0) / totalLeads);
        m.put("totalTestDrives", testDriveRepository.count());
        m.put("totalBookings", bookingRepository.count());
        m.put("totalSales", saleRepository.count());
        m.put("totalRevenue", revenue);
        return m;
    }

    @GetMapping("/config")
    public Map<String, Object> config() {
        Map<String, Object> cfg = new LinkedHashMap<>();
        cfg.put("defaultTaxRate", 0.18);
        cfg.put("defaultRegistrationCharges", 15000);
        cfg.put("defaultInsuranceRate", 0.03);
        cfg.put("assignmentModes", List.of("FIFO", "ROUND_ROBIN"));
        return cfg;
    }

    @GetMapping("/activity-logs")
    public List<ActivityLog> activityLogs() {
        return activityLogRepository.findAll();
    }

    private Long currentUserId(Principal principal) {
        if (principal == null) return null;
        return userRepository.findByEmail(principal.getName()).map(User::getId).orElse(null);
    }
}
