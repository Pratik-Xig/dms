package com.dms.api.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "enquiries")
public class Enquiry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long customerId;
    private String name;
    private String phone;
    private String modelInterest;
    private String source;

    @Enumerated(EnumType.STRING)
    private EnquiryStatus status = EnquiryStatus.OPEN;

    private String remarks;
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getModelInterest() { return modelInterest; }
    public void setModelInterest(String modelInterest) { this.modelInterest = modelInterest; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public EnquiryStatus getStatus() { return status; }
    public void setStatus(EnquiryStatus status) { this.status = status; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
