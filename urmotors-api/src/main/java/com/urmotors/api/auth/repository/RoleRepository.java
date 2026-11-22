package com.urmotors.api.auth.repository;

import com.urmotors.api.auth.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
}
