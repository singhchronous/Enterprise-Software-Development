package com.academicerp.salary.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.academicerp.salary.entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    Optional<Employee> findByEmailIgnoreCase(String email);

    /**
     * Employees whose name, email, title or department contains the search text.
     * An empty string matches everyone.
     */
    @Query("""
            select e from Employee e left join fetch e.department d
            where lower(concat(e.firstName, ' ', coalesce(e.lastName, ''))) like lower(concat('%', :search, '%'))
               or lower(e.email) like lower(concat('%', :search, '%'))
               or lower(coalesce(e.title, '')) like lower(concat('%', :search, '%'))
               or lower(coalesce(d.name, '')) like lower(concat('%', :search, '%'))
            order by e.firstName, e.lastName
            """)
    List<Employee> search(@Param("search") String search);
}
