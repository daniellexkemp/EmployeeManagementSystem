package com.employeemanagement.repository;

import com.employeemanagement.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<Users, Long> {

    Optional<Users> findByUsername(String username);
    List<Users> findByRoleAndEnabledTrue(String role);

    // Check whether a username already exists.
    boolean existsByUsername(String username);

    // Check whether an employee already has a user account.
    boolean existsByEmployee_Id(Long employeeId);

    // Find the employment status of the employee linked to a user.
    @Query("SELECT u.employee.employmentStatus FROM Users u WHERE u.username = :username")
    Optional<String> findEmploymentStatusByUsername(@Param("username") String username);
}