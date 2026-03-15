package com.dms.api.controller;

import com.dms.api.dto.ExchangeEstimateRequest;
import com.dms.api.dto.ExchangeEstimateResponse;
import com.dms.api.model.*;
import com.dms.api.repo.*;
import com.dms.api.service.AuditService;
import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/employee")
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('EMPLOYEE','DEALER','ADMIN')")
@SuppressWarnings("null")
public class EmployeeController {

    private final LeadRepository leadRepository;
    private final CustomerRepository customerRepository;
    private final TestDriveRepository testDriveRepository;
    private final BookingRepository bookingRepository;
    private final QuotationRepository quotationRepository;
    private final EnquiryRepository enquiryRepository;
    private final InsurancePolicyRepository insurancePolicyRepository;
    private final SaleRepository saleRepository;
    private final VehicleRepository vehicleRepository;
    private final DiscountRuleRepository discountRuleRepository;
    private final ExchangeRecordRepository exchangeRecordRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public EmployeeController(LeadRepository leadRepository,
                              CustomerRepository customerRepository,
                              TestDriveRepository testDriveRepository,
                              BookingRepository bookingRepository,
                              QuotationRepository quotationRepository,
                              EnquiryRepository enquiryRepository,
                              InsurancePolicyRepository insurancePolicyRepository,
                              SaleRepository saleRepository,
                              VehicleRepository vehicleRepository,
                              DiscountRuleRepository discountRuleRepository,
                              ExchangeRecordRepository exchangeRecordRepository,
                              EmployeeRepository employeeRepository,
                              UserRepository userRepository,
                              AuditService auditService) {
        this.leadRepository = leadRepository;
        this.customerRepository = customerRepository;
        this.testDriveRepository = testDriveRepository;
        this.bookingRepository = bookingRepository;
        this.quotationRepository = quotationRepository;
        this.enquiryRepository = enquiryRepository;
        this.insurancePolicyRepository = insurancePolicyRepository;
        this.saleRepository = saleRepository;
        this.vehicleRepository = vehicleRepository;
        this.discountRuleRepository = discountRuleRepository;
        this.exchangeRecordRepository = exchangeRecordRepository;
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    @GetMapping("/leads")
    public List<Lead> leads(@RequestParam(required = false) Long employeeId) {
        if (employeeId != null) return leadRepository.findByEmployeeId(employeeId);
        return leadRepository.findAll();
    }

    @GetMapping("/my-leads")
    public List<Lead> myLeads(Principal principal) {
        Long employeeId = currentEmployeeId(principal);
        if (employeeId == null) return List.of();
        return leadRepository.findByEmployeeId(employeeId);
    }

    @GetMapping("/customers")
    public List<Customer> customers(@RequestParam(required = false) Long employeeId) {
        if (employeeId != null) return customerRepository.findByEmployeeId(employeeId);
        return customerRepository.findAll();
    }

    @GetMapping("/my-customers")
    public List<Customer> myCustomers(Principal principal) {
        Long employeeId = currentEmployeeId(principal);
        if (employeeId == null) return List.of();
        return customerRepository.findByEmployeeId(employeeId);
    }

    @PostMapping("/customers")
    public Customer createCustomer(@RequestBody Customer customer, Principal principal) {
        Long employeeId = currentEmployeeId(principal);
        Long dealerId = currentDealerId(principal);
        if (employeeId != null) customer.setEmployeeId(employeeId);
        if (dealerId != null) customer.setDealerId(dealerId);
        Customer saved = customerRepository.save(customer);
        auditService.log(currentUserId(principal), "CREATE", "Customer", String.valueOf(saved.getId()), "employee create customer");
        return saved;
    }

    @PutMapping("/customers/{id}")
    public Customer updateCustomer(@PathVariable Long id, @RequestBody Customer customer, Principal principal) {
        Customer existing = customerRepository.findById(id).orElseThrow();
        existing.setName(customer.getName());
        existing.setPhone(customer.getPhone());
        existing.setEmail(customer.getEmail());
        existing.setAddress(customer.getAddress());
        if (customer.getLeadId() != null) existing.setLeadId(customer.getLeadId());
        Customer saved = customerRepository.save(existing);
        auditService.log(currentUserId(principal), "UPDATE", "Customer", String.valueOf(saved.getId()), "employee update customer");
        return saved;
    }

    @DeleteMapping("/customers/{id}")
    public void deleteCustomer(@PathVariable Long id, Principal principal) {
        customerRepository.deleteById(id);
        auditService.log(currentUserId(principal), "DELETE", "Customer", String.valueOf(id), "employee delete customer");
    }

    @GetMapping("/stats")
    public Map<String, Object> employeeStats(@RequestParam(required = false) Long employeeId) {
        Long empId = employeeId;
        if (empId == null) {
            return Map.of("error", "employeeId is required when calling /employee/stats directly");
        }
        return buildStats(empId);
    }

    @GetMapping("/my-stats")
    public Map<String, Object> myStats(Principal principal) {
        Long employeeId = currentEmployeeId(principal);
        if (employeeId == null) return Map.of("error", "Employee profile not mapped for this user");
        return buildStats(employeeId);
    }

    @PutMapping("/update-status/{leadId}")
    public Lead updateStatus(@PathVariable Long leadId, @RequestParam PipelineStage stage, Principal principal) {
        Lead lead = leadRepository.findById(leadId).orElseThrow();
        lead.setStage(stage);
        if (stage == PipelineStage.WON) {
            lead.setStatus("CLOSED_WON");
        } else if (stage == PipelineStage.LOST) {
            lead.setStatus("CLOSED_LOST");
        }
        Lead saved = leadRepository.save(lead);
        auditService.log(currentUserId(principal), "PIPELINE_UPDATE", "Lead", String.valueOf(saved.getId()), "stage=" + stage.name());
        return saved;
    }

    @GetMapping("/test-drives")
    public List<TestDrive> testDrives(@RequestParam(required = false) Long employeeId) {
        if (employeeId != null) return testDriveRepository.findByEmployeeId(employeeId);
        return testDriveRepository.findAll();
    }

    @GetMapping("/my-test-drives")
    public List<TestDrive> myTestDrives(Principal principal) {
        Long employeeId = currentEmployeeId(principal);
        if (employeeId == null) return List.of();
        return testDriveRepository.findByEmployeeId(employeeId);
    }

    @PostMapping("/test-drives")
    public TestDrive createTestDrive(@RequestBody TestDrive testDrive, Principal principal) {
        if (testDrive.getLeadId() != null) {
            leadRepository.findById(testDrive.getLeadId()).ifPresent(lead -> {
                lead.setStage(PipelineStage.TEST_DRIVE);
                leadRepository.save(lead);
            });
        }
        TestDrive saved = testDriveRepository.save(testDrive);
        auditService.log(currentUserId(principal), "CREATE", "TestDrive", String.valueOf(saved.getId()), "schedule test drive");
        return saved;
    }

    @PutMapping("/test-drives/{id}/status")
    public TestDrive updateTestDriveStatus(@PathVariable Long id, @RequestParam TestDriveStatus status, Principal principal) {
        TestDrive td = testDriveRepository.findById(id).orElseThrow();
        td.setStatus(status);
        TestDrive saved = testDriveRepository.save(td);
        auditService.log(currentUserId(principal), "STATUS_UPDATE", "TestDrive", String.valueOf(saved.getId()), "status=" + status.name());
        return saved;
    }

    @DeleteMapping("/test-drives/{id}")
    public void deleteTestDrive(@PathVariable Long id, Principal principal) {
        testDriveRepository.deleteById(id);
        auditService.log(currentUserId(principal), "DELETE", "TestDrive", String.valueOf(id), "test drive delete");
    }

    @GetMapping("/bookings")
    public List<Booking> bookings(@RequestParam(required = false) Long employeeId) {
        if (employeeId != null) return bookingRepository.findByEmployeeId(employeeId);
        return bookingRepository.findAll();
    }

    @GetMapping("/my-bookings")
    public List<Booking> myBookings(Principal principal) {
        Long employeeId = currentEmployeeId(principal);
        if (employeeId == null) return List.of();
        return bookingRepository.findByEmployeeId(employeeId);
    }

    @PostMapping("/bookings")
    public Booking createBooking(@RequestBody Booking booking, Principal principal) {
        booking.setTokenId("BK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        if (booking.getBookingDate() == null) {
            booking.setBookingDate(LocalDate.now());
        }
        Booking saved = bookingRepository.save(booking);
        auditService.log(currentUserId(principal), "CREATE", "Booking", String.valueOf(saved.getId()), "token=" + saved.getTokenId());
        return saved;
    }

    @PutMapping("/bookings/{id}/status")
    public Booking updateBookingStatus(@PathVariable Long id, @RequestParam BookingStatus status, Principal principal) {
        Booking booking = bookingRepository.findById(id).orElseThrow();
        booking.setStatus(status);
        Booking saved = bookingRepository.save(booking);
        if (status == BookingStatus.DELIVERED) {
            Sale sale = new Sale();
            sale.setCustomerId(saved.getCustomerId());
            sale.setVehicleId(saved.getVehicleId());
            sale.setPrice(saved.getAmount() == null ? BigDecimal.ZERO : saved.getAmount());
            sale.setSaleDate(LocalDate.now());
            sale.setBookingId(saved.getId());
            saleRepository.save(sale);
        }
        auditService.log(currentUserId(principal), "STATUS_UPDATE", "Booking", String.valueOf(saved.getId()), "status=" + status.name());
        return saved;
    }

    @DeleteMapping("/bookings/{id}")
    public void deleteBooking(@PathVariable Long id, Principal principal) {
        bookingRepository.deleteById(id);
        auditService.log(currentUserId(principal), "DELETE", "Booking", String.valueOf(id), "booking delete");
    }

    @GetMapping("/quotations")
    public List<Quotation> quotations(@RequestParam(required = false) Long customerId) {
        if (customerId != null) return quotationRepository.findByCustomerId(customerId);
        return quotationRepository.findAll();
    }

    @PostMapping("/quotations")
    public Quotation createQuotation(@RequestBody Quotation quotation, Principal principal) {
        BigDecimal finalPrice = quotation.getBasePrice()
                .add(quotation.getTaxes())
                .add(quotation.getRegistrationCharges())
                .add(quotation.getInsuranceAmount())
                .add(quotation.getAccessoriesAmount())
                .subtract(quotation.getDiscountAmount())
                .subtract(quotation.getExchangeValue());
        quotation.setFinalPrice(finalPrice.max(BigDecimal.ZERO));
        if (quotation.getValidityDate() == null) quotation.setValidityDate(LocalDate.now().plusDays(7));
        Quotation saved = quotationRepository.save(quotation);
        auditService.log(currentUserId(principal), "CREATE", "Quotation", String.valueOf(saved.getId()), "finalPrice=" + saved.getFinalPrice());
        return saved;
    }

    @GetMapping("/enquiries")
    public List<Enquiry> enquiries() {
        return enquiryRepository.findAll();
    }

    @PostMapping("/enquiries")
    public Enquiry createEnquiry(@RequestBody Enquiry enquiry, Principal principal) {
        Enquiry saved = enquiryRepository.save(enquiry);
        auditService.log(currentUserId(principal), "CREATE", "Enquiry", String.valueOf(saved.getId()), "new enquiry");
        return saved;
    }

    @PostMapping("/enquiries/{id}/convert-to-lead")
    public Lead convertEnquiry(@PathVariable Long id, @RequestParam Long dealerId, @RequestParam Long employeeId, Principal principal) {
        Enquiry enquiry = enquiryRepository.findById(id).orElseThrow();
        Lead lead = new Lead();
        lead.setName(enquiry.getName());
        lead.setPhone(enquiry.getPhone());
        lead.setSource(enquiry.getSource());
        lead.setInterestModel(enquiry.getModelInterest());
        lead.setDealerId(dealerId);
        lead.setEmployeeId(employeeId);
        Lead saved = leadRepository.save(lead);
        enquiry.setStatus(EnquiryStatus.CLOSED);
        enquiryRepository.save(enquiry);
        auditService.log(currentUserId(principal), "CONVERT", "Enquiry", String.valueOf(id), "leadId=" + saved.getId());
        return saved;
    }

    @GetMapping("/insurance")
    public List<InsurancePolicy> insurancePolicies() {
        return insurancePolicyRepository.findAll();
    }

    @PostMapping("/insurance")
    public InsurancePolicy saveInsurance(@RequestBody InsurancePolicy policy, Principal principal) {
        InsurancePolicy saved = insurancePolicyRepository.save(policy);
        auditService.log(currentUserId(principal), "UPSERT", "Insurance", String.valueOf(saved.getId()), "policy upsert");
        return saved;
    }

    @PutMapping("/insurance/{id}")
    public InsurancePolicy updateInsurance(@PathVariable Long id, @RequestBody InsurancePolicy policy, Principal principal) {
        policy.setId(id);
        InsurancePolicy saved = insurancePolicyRepository.save(policy);
        auditService.log(currentUserId(principal), "UPDATE", "Insurance", String.valueOf(saved.getId()), "policy update");
        return saved;
    }

    @DeleteMapping("/insurance/{id}")
    public void deleteInsurance(@PathVariable Long id, Principal principal) {
        insurancePolicyRepository.deleteById(id);
        auditService.log(currentUserId(principal), "DELETE", "Insurance", String.valueOf(id), "policy delete");
    }

    @GetMapping("/inventory")
    public List<Vehicle> inventory(@RequestParam(required = false) Long dealerId, Principal principal) {
        Long targetDealerId = dealerId != null ? dealerId : currentDealerId(principal);
        if (targetDealerId == null) return vehicleRepository.findAll();
        return vehicleRepository.findByDealerId(targetDealerId);
    }

    @GetMapping("/inventory-summary")
    public Map<String, Object> inventorySummary(@RequestParam(required = false) Long dealerId, Principal principal) {
        Long targetDealerId = dealerId != null ? dealerId : currentDealerId(principal);
        List<Vehicle> vehicles = targetDealerId == null ? vehicleRepository.findAll() : vehicleRepository.findByDealerId(targetDealerId);

        int totalUnits = vehicles.stream().mapToInt(v -> v.getStock() == null ? 0 : v.getStock()).sum();
        int inShop = vehicles.stream()
                .filter(v -> "DEALER_SHOP".equalsIgnoreCase(v.getLocationType()))
                .mapToInt(v -> v.getStock() == null ? 0 : v.getStock())
                .sum();
        int inStorage = vehicles.stream()
                .filter(v -> "GARAGE_STORAGE".equalsIgnoreCase(v.getLocationType()))
                .mapToInt(v -> v.getStock() == null ? 0 : v.getStock())
                .sum();

        Map<String, Integer> byLocation = new LinkedHashMap<>();
        for (Vehicle vehicle : vehicles) {
            String key = (vehicle.getLocationName() == null || vehicle.getLocationName().isBlank()) ? "Unknown Location" : vehicle.getLocationName();
            int current = byLocation.getOrDefault(key, 0);
            byLocation.put(key, current + (vehicle.getStock() == null ? 0 : vehicle.getStock()));
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalVehicles", totalUnits);
        summary.put("dealerShopVehicles", inShop);
        summary.put("storageVehicles", inStorage);
        summary.put("locationBreakdown", byLocation);
        return summary;
    }

    @GetMapping("/discounts")
    public List<DiscountRule> discounts(@RequestParam(required = false) Long dealerId, Principal principal) {
        Long targetDealerId = dealerId != null ? dealerId : currentDealerId(principal);
        if (targetDealerId == null) return discountRuleRepository.findAll();
        return discountRuleRepository.findByDealerId(targetDealerId);
    }

    @GetMapping("/exchanges")
    public List<ExchangeRecord> exchanges(@RequestParam(required = false) Long customerId) {
        if (customerId != null) return exchangeRecordRepository.findByCustomerId(customerId);
        return exchangeRecordRepository.findAll();
    }

    @PostMapping("/exchanges")
    public ExchangeRecord createExchange(@RequestBody ExchangeRecord exchangeRecord, Principal principal) {
        if (exchangeRecord.getEstimatedValue() == null || exchangeRecord.getEstimatedValue().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estimated value is required. Use /employee/exchanges/estimate first.");
        }
        if (exchangeRecord.getStatus() == null || exchangeRecord.getStatus().isBlank()) {
            exchangeRecord.setStatus("INSPECTION_PENDING");
        }
        ExchangeRecord saved = exchangeRecordRepository.save(exchangeRecord);
        auditService.log(currentUserId(principal), "CREATE", "Exchange", String.valueOf(saved.getId()), "exchange create");
        return saved;
    }

    @PostMapping("/exchanges/estimate")
    public ExchangeEstimateResponse estimateExchange(@RequestBody ExchangeEstimateRequest request) {
        if (request.getTargetVehicleId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "targetVehicleId is required");
        }

        Vehicle target = vehicleRepository.findById(request.getTargetVehicleId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Target vehicle not found"));

        BigDecimal exShowroom = target.getExShowroomPrice() == null ? BigDecimal.ZERO : target.getExShowroomPrice();
        BigDecimal taxes = exShowroom.multiply(BigDecimal.valueOf(0.18));
        BigDecimal registration = BigDecimal.valueOf(15000);
        BigDecimal insurance = exShowroom.multiply(BigDecimal.valueOf(0.03));
        BigDecimal onRoad = exShowroom.add(taxes).add(registration).add(insurance);

        int age = request.getVehicleYear() == null ? 7 : Math.max(0, LocalDate.now().getYear() - request.getVehicleYear());
        BigDecimal depreciationFactor = BigDecimal.valueOf(Math.max(0.25, 0.7 - (age * 0.05)));
        BigDecimal mileagePenalty = request.getMileage() == null ? BigDecimal.ZERO : BigDecimal.valueOf(request.getMileage()).multiply(BigDecimal.valueOf(0.20));

        BigDecimal estimatedExchange = onRoad.multiply(BigDecimal.valueOf(0.35)).multiply(depreciationFactor).subtract(mileagePenalty);
        if (estimatedExchange.compareTo(BigDecimal.valueOf(50000)) < 0) {
            estimatedExchange = BigDecimal.valueOf(50000);
        }
        BigDecimal netPayable = onRoad.subtract(estimatedExchange).max(BigDecimal.ZERO);

        return new ExchangeEstimateResponse(
                estimatedExchange.setScale(0, java.math.RoundingMode.HALF_UP),
                onRoad.setScale(0, java.math.RoundingMode.HALF_UP),
                netPayable.setScale(0, java.math.RoundingMode.HALF_UP));
    }

    @PutMapping("/exchanges/{id}/book-inspection")
    public ExchangeRecord bookInspection(@PathVariable Long id, @RequestParam LocalDate date, Principal principal) {
        ExchangeRecord record = exchangeRecordRepository.findById(id).orElseThrow();
        record.setInspectionDate(date);
        record.setInspectionStatus("BOOKED");
        record.setStatus("INSPECTION_BOOKED");
        ExchangeRecord saved = exchangeRecordRepository.save(record);
        auditService.log(currentUserId(principal), "BOOK_INSPECTION", "Exchange", String.valueOf(saved.getId()), "date=" + date);
        return saved;
    }

    @PutMapping("/exchanges/{id}/complete-inspection")
    public ExchangeRecord completeInspection(@PathVariable Long id,
                                             @RequestParam BigDecimal finalValue,
                                             @RequestParam(required = false) String notes,
                                             Principal principal) {
        ExchangeRecord record = exchangeRecordRepository.findById(id).orElseThrow();
        record.setFinalValue(finalValue);
        record.setInspectionStatus("COMPLETED");
        record.setInspectionNotes(notes);
        record.setStatus("APPROVED_FOR_EXCHANGE");
        ExchangeRecord saved = exchangeRecordRepository.save(record);
        auditService.log(currentUserId(principal), "COMPLETE_INSPECTION", "Exchange", String.valueOf(saved.getId()), "finalValue=" + finalValue);
        return saved;
    }

    @PutMapping("/exchanges/{id}")
    public ExchangeRecord updateExchange(@PathVariable Long id, @RequestBody ExchangeRecord exchangeRecord, Principal principal) {
        exchangeRecord.setId(id);
        ExchangeRecord saved = exchangeRecordRepository.save(exchangeRecord);
        auditService.log(currentUserId(principal), "UPDATE", "Exchange", String.valueOf(saved.getId()), "exchange update");
        return saved;
    }

    @DeleteMapping("/exchanges/{id}")
    public void deleteExchange(@PathVariable Long id, Principal principal) {
        exchangeRecordRepository.deleteById(id);
        auditService.log(currentUserId(principal), "DELETE", "Exchange", String.valueOf(id), "exchange delete");
    }

    private Map<String, Object> buildStats(Long employeeId) {
        List<Lead> leads = leadRepository.findByEmployeeId(employeeId);
        List<Customer> customers = customerRepository.findByEmployeeId(employeeId);
        List<TestDrive> testDrives = testDriveRepository.findByEmployeeId(employeeId);
        List<Booking> bookings = bookingRepository.findByEmployeeId(employeeId);

        long wonLeads = leads.stream().filter(l -> l.getStage() == PipelineStage.WON).count();
        long lostLeads = leads.stream().filter(l -> l.getStage() == PipelineStage.LOST).count();
        long deliveredBookings = bookings.stream().filter(b -> b.getStatus() == BookingStatus.DELIVERED).count();
        double conversionRate = leads.isEmpty() ? 0.0 : (wonLeads * 100.0) / leads.size();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("employeeId", employeeId);
        stats.put("totalLeads", leads.size());
        stats.put("wonLeads", wonLeads);
        stats.put("lostLeads", lostLeads);
        stats.put("conversionRate", conversionRate);
        stats.put("totalCustomers", customers.size());
        stats.put("totalTestDrives", testDrives.size());
        stats.put("totalBookings", bookings.size());
        stats.put("deliveredBookings", deliveredBookings);
        return stats;
    }

    private Long currentEmployeeId(Principal principal) {
        if (principal == null) return null;
        return employeeRepository.findByEmail(principal.getName()).map(Employee::getId).orElse(null);
    }

    private Long currentDealerId(Principal principal) {
        if (principal == null) return null;
        return userRepository.findByEmail(principal.getName()).map(User::getDealerId).orElse(null);
    }

    private Long currentUserId(Principal principal) {
        if (principal == null) return null;
        return userRepository.findByEmail(principal.getName()).map(User::getId).orElse(null);
    }
}
