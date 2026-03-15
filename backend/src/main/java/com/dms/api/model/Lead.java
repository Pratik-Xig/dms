package com.dms.api.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "leads")
public class Lead {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String phone;

    private String email;
    private String source;
    private String interestModel;
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PipelineStage stage = PipelineStage.NEW;

    private String status = "OPEN";

    private Long dealerId;
    private Long employeeId;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    private Instant stageUpdatedAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getInterestModel() { return interestModel; }
    public void setInterestModel(String interestModel) { this.interestModel = interestModel; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public PipelineStage getStage() { return stage; }
    public void setStage(PipelineStage stage) { this.stage = stage; this.stageUpdatedAt = Instant.now(); }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getDealerId() { return dealerId; }
    public void setDealerId(Long dealerId) { this.dealerId = dealerId; }
    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getStageUpdatedAt() { return stageUpdatedAt; }
    public void setStageUpdatedAt(Instant stageUpdatedAt) { this.stageUpdatedAt = stageUpdatedAt; }
}
