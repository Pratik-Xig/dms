package com.dms.api.dto;

public class ExchangeEstimateRequest {
    private Long targetVehicleId;
    private Integer vehicleYear;
    private Integer mileage;

    public Long getTargetVehicleId() { return targetVehicleId; }
    public void setTargetVehicleId(Long targetVehicleId) { this.targetVehicleId = targetVehicleId; }
    public Integer getVehicleYear() { return vehicleYear; }
    public void setVehicleYear(Integer vehicleYear) { this.vehicleYear = vehicleYear; }
    public Integer getMileage() { return mileage; }
    public void setMileage(Integer mileage) { this.mileage = mileage; }
}
