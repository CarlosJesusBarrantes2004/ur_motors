package com.urmotors.api.staff.repository;

import com.urmotors.api.staff.entity.Position;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PositionRepository extends JpaRepository<Position, Long> {
}
