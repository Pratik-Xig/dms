package com.dms.api.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "lead_assignments")
public class LeadAssignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long leadId;
    private Long employeeId;
    private Instant assignedTime = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getLeadId() { return leadId; }
    public void setLeadId(Long leadId) { this.leadId = leadId; }
    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
    public Instant getAssignedTime() { return assignedTime; }
    public void setAssignedTime(Instant assignedTime) { this.assignedTime = assignedTime; }
}
