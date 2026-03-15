package com.dms.api.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "exchanges")
public class ExchangeRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long customerId;
    private Long quotationId;
    private Long bookingId;
    private Long targetVehicleId;

    private String oldVehicleModel;
    private String make;
    private Integer vehicleYear;
    private Integer mileage;

    private BigDecimal estimatedValue = BigDecimal.ZERO;
    private BigDecimal finalValue = BigDecimal.ZERO;

    private String status = "PENDING";
    private LocalDate inspectionDate;
    private String inspectionStatus = "NOT_BOOKED";
    private String inspectionNotes;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public Long getQuotationId() { return quotationId; }
    public void setQuotationId(Long quotationId) { this.quotationId = quotationId; }
    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    public Long getTargetVehicleId() { return targetVehicleId; }
    public void setTargetVehicleId(Long targetVehicleId) { this.targetVehicleId = targetVehicleId; }
    public String getOldVehicleModel() { return oldVehicleModel; }
    public void setOldVehicleModel(String oldVehicleModel) { this.oldVehicleModel = oldVehicleModel; }
    public String getMake() { return make; }
    public void setMake(String make) { this.make = make; }
    public Integer getVehicleYear() { return vehicleYear; }
    public void setVehicleYear(Integer vehicleYear) { this.vehicleYear = vehicleYear; }
    public Integer getMileage() { return mileage; }
    public void setMileage(Integer mileage) { this.mileage = mileage; }
    public BigDecimal getEstimatedValue() { return estimatedValue; }
    public void setEstimatedValue(BigDecimal estimatedValue) { this.estimatedValue = estimatedValue; }
    public BigDecimal getFinalValue() { return finalValue; }
    public void setFinalValue(BigDecimal finalValue) { this.finalValue = finalValue; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getInspectionDate() { return inspectionDate; }
    public void setInspectionDate(LocalDate inspectionDate) { this.inspectionDate = inspectionDate; }
    public String getInspectionStatus() { return inspectionStatus; }
    public void setInspectionStatus(String inspectionStatus) { this.inspectionStatus = inspectionStatus; }
    public String getInspectionNotes() { return inspectionNotes; }
    public void setInspectionNotes(String inspectionNotes) { this.inspectionNotes = inspectionNotes; }
}
