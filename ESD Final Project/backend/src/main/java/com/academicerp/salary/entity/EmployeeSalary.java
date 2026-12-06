package com.academicerp.salary.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * One salary disbursement: the pay of one employee for one month.
 */
@Entity
@Table(name = "employee_salary")
public class EmployeeSalary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    /** Always the first day of the month this pay is for. */
    @Column(name = "salary_month", nullable = false)
    private LocalDate salaryMonth;

    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    @Column(name = "basic_pay", nullable = false, precision = 12, scale = 2)
    private BigDecimal basicPay;

    @Column(name = "allowances", nullable = false, precision = 12, scale = 2)
    private BigDecimal allowances;

    @Column(name = "deductions", nullable = false, precision = 12, scale = 2)
    private BigDecimal deductions;

    /** Net pay = basicPay + allowances - deductions. */
    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "description")
    private String description;

    protected EmployeeSalary() {
        // for JPA
    }

    public EmployeeSalary(Employee employee) {
        this.employee = employee;
    }

    /** Sets every pay field and recomputes the net amount, so it can never drift. */
    public void setPay(LocalDate salaryMonth, LocalDate paymentDate, BigDecimal basicPay,
                       BigDecimal allowances, BigDecimal deductions, String description) {
        this.salaryMonth = salaryMonth;
        this.paymentDate = paymentDate;
        this.basicPay = basicPay;
        this.allowances = allowances;
        this.deductions = deductions;
        this.amount = basicPay.add(allowances).subtract(deductions);
        this.description = description;
    }

    public BigDecimal getGrossPay() {
        return basicPay.add(allowances);
    }

    public Integer getId() {
        return id;
    }

    public Employee getEmployee() {
        return employee;
    }

    public LocalDate getSalaryMonth() {
        return salaryMonth;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public BigDecimal getBasicPay() {
        return basicPay;
    }

    public BigDecimal getAllowances() {
        return allowances;
    }

    public BigDecimal getDeductions() {
        return deductions;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }
}
