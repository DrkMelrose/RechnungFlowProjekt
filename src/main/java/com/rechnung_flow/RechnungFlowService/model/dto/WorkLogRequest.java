package com.rechnung_flow.RechnungFlowService.model.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class WorkLogRequest {

    private Long employeeId;
    private Long cleaningObjectId;
    private LocalDate workDate;
    private BigDecimal hours;
    private String description;
    private boolean approved;

    public WorkLogRequest() {
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public Long getCleaningObjectId() {
        return cleaningObjectId;
    }

    public void setCleaningObjectId(Long cleaningObjectId) {
        this.cleaningObjectId = cleaningObjectId;
    }

    public LocalDate getWorkDate() {
        return workDate;
    }

    public void setWorkDate(LocalDate workDate) {
        this.workDate = workDate;
    }

    public BigDecimal getHours() {
        return hours;
    }

    public void setHours(BigDecimal hours) {
        this.hours = hours;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isApproved(){
        return approved;
    }

    public void setApproved(boolean approved){
        this.approved = approved;
    }
}