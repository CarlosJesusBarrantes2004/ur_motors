package com.urmotors.api.staff.repository;

import com.urmotors.api.staff.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
}
