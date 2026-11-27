package com.rechnung_flow.RechnungFlowService.model.enteties;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "work_logs")
public class WorkLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne
    @JoinColumn(name = "cleaning_object_id", nullable = false)
    private CleaningObject cleaningObject;

    @ManyToOne
    @JoinColumn(name = "invoice_id")
    private Invoice invoice;

    @Column(name = "work_date", nullable = false)
    private LocalDate date;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal hours;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private boolean approved;

    public WorkLog() {
    }

    public WorkLog(
            Employee employee,
            CleaningObject cleaningObject,
            LocalDate date,
            BigDecimal hours,
            String description,
            boolean approved
    ) {
        this.employee = employee;
        this.cleaningObject = cleaningObject;
        this.date = date;
        this.hours = hours;
        this.description = description;
        this.approved = approved;
    }

    public Long getId() {
        return id;
    }

    public Employee getEmployee() {
        return employee;
    }

    public CleaningObject getCleaningObject() {
        return cleaningObject;
    }

    public Invoice getInvoice() {
        return invoice;
    }

    public LocalDate getDate() {
        return date;
    }

    public BigDecimal getHours() {
        return hours;
    }

    public String getDescription() {
        return description;
    }

    public boolean isApproved() {
        return approved;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public void setCleaningObject(CleaningObject cleaningObject) {
        this.cleaningObject = cleaningObject;
    }

    public void setInvoice(Invoice invoice) {
        this.invoice = invoice;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setHours(BigDecimal hours) {
        this.hours = hours;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }
}