package com.academicerp.salary.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.academicerp.salary.entity.EmployeeSalary;

public interface EmployeeSalaryRepository extends JpaRepository<EmployeeSalary, Integer> {

    /** Full history of one employee, newest month first. */
    List<EmployeeSalary> findByEmployee_IdOrderBySalaryMonthDesc(Integer employeeId);

    /** History of one employee within a date range of salary months, newest first. */
    List<EmployeeSalary> findByEmployee_IdAndSalaryMonthBetweenOrderBySalaryMonthDesc(
            Integer employeeId, LocalDate from, LocalDate to);

    /** A record only if it belongs to this employee (used so faculty see only their own). */
    Optional<EmployeeSalary> findByIdAndEmployee_Id(Integer id, Integer employeeId);

    boolean existsByEmployee_IdAndSalaryMonth(Integer employeeId, LocalDate salaryMonth);

    boolean existsByEmployee_IdAndSalaryMonthAndIdNot(Integer employeeId, LocalDate salaryMonth, Integer id);
}
