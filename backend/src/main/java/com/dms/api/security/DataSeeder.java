package com.dms.api.security;

import com.dms.api.model.*;
import com.dms.api.repo.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DealerRepository dealerRepository;
    private final EmployeeRepository employeeRepository;
    private final VehicleRepository vehicleRepository;
    private final DiscountRuleRepository discountRuleRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      DealerRepository dealerRepository,
                      EmployeeRepository employeeRepository,
                      VehicleRepository vehicleRepository,
                      DiscountRuleRepository discountRuleRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.dealerRepository = dealerRepository;
        this.employeeRepository = employeeRepository;
        this.vehicleRepository = vehicleRepository;
        this.discountRuleRepository = discountRuleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Dealer dealer = dealerRepository.findAll().stream().findFirst().orElseGet(() -> {
            Dealer d = new Dealer();
            d.setName("City Motors");
            d.setCode("CM001");
            d.setLocation("Delhi");
            d.setContact("9999999999");
            return dealerRepository.save(d);
        });

        if (employeeRepository.findAll().isEmpty()) {
            Employee e = new Employee();
            e.setName("Sales Executive");
            e.setEmail("employee@dms.local");
            e.setPhone("9000000001");
            e.setDealerId(dealer.getId());
            e.setRoleInDealer("SALES");
            employeeRepository.save(e);
        }

        upsertUser("Admin User", "admin@dms.local", "Admin@123", Role.ADMIN, null);
        upsertUser("Dealer User", "dealer@dms.local", "Dealer@123", Role.DEALER, dealer.getId());
        upsertUser("Employee User", "employee@dms.local", "Employee@123", Role.EMPLOYEE, dealer.getId());

        seedVehicles(dealer.getId());
        seedDiscounts(dealer.getId());
    }

    private void upsertUser(String name, String email, String rawPassword, Role role, Long dealerId) {
        userRepository.findByEmail(email).orElseGet(() -> {
            User user = new User();
            user.setName(name);
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(rawPassword));
            user.setRole(role);
            user.setDealerId(dealerId);
            return userRepository.save(user);
        });
    }

    private void seedVehicles(Long dealerId) {
        if (!vehicleRepository.findByDealerId(dealerId).isEmpty()) return;

        vehicleRepository.save(buildVehicle("Nexon", "XZ+", "VIN-CM-001", 1120000, 2, "DEALER_SHOP", "Showroom Front Bay", dealerId));
        vehicleRepository.save(buildVehicle("Harrier", "XZA", "VIN-CM-002", 1850000, 1, "DEALER_SHOP", "Demo Display Dock", dealerId));
        vehicleRepository.save(buildVehicle("Creta", "SX", "VIN-CM-003", 1450000, 6, "GARAGE_STORAGE", "Big Garage - Block A", dealerId));
        vehicleRepository.save(buildVehicle("Seltos", "HTX", "VIN-CM-004", 1580000, 5, "GARAGE_STORAGE", "Storage Unit - West Yard", dealerId));
        vehicleRepository.save(buildVehicle("XUV700", "AX7", "VIN-CM-005", 2050000, 4, "GARAGE_STORAGE", "Big Garage - Block B", dealerId));
    }

    private Vehicle buildVehicle(String model, String variant, String vin, int exShowroom, int stock, String locationType, String locationName, Long dealerId) {
        Vehicle v = new Vehicle();
        v.setModel(model);
        v.setVariant(variant);
        v.setVin(vin);
        v.setExShowroomPrice(BigDecimal.valueOf(exShowroom));
        v.setStock(stock);
        v.setStatus("AVAILABLE");
        v.setLocationType(locationType);
        v.setLocationName(locationName);
        v.setDealerId(dealerId);
        return v;
    }

    private void seedDiscounts(Long dealerId) {
        if (!discountRuleRepository.findByDealerId(dealerId).isEmpty()) return;
        var vehicles = vehicleRepository.findByDealerId(dealerId);
        if (vehicles.isEmpty()) return;

        DiscountRule d1 = new DiscountRule();
        d1.setDealerId(dealerId);
        d1.setVehicleId(vehicles.get(0).getId());
        d1.setType("FESTIVE_FLAT");
        d1.setValue(BigDecimal.valueOf(25000));
        d1.setValidFrom(LocalDate.now().minusDays(2));
        d1.setValidTo(LocalDate.now().plusDays(20));
        d1.setMaxAllowedByRole(BigDecimal.valueOf(40000));

        DiscountRule d2 = new DiscountRule();
        d2.setDealerId(dealerId);
        d2.setVehicleId(vehicles.get(Math.min(1, vehicles.size() - 1)).getId());
        d2.setType("EXCHANGE_BONUS");
        d2.setValue(BigDecimal.valueOf(35000));
        d2.setValidFrom(LocalDate.now().minusDays(1));
        d2.setValidTo(LocalDate.now().plusDays(30));
        d2.setMaxAllowedByRole(BigDecimal.valueOf(50000));

        discountRuleRepository.save(d1);
        discountRuleRepository.save(d2);
    }
}
