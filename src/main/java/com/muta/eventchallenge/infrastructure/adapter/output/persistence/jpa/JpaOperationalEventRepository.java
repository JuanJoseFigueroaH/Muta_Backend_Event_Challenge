package com.muta.eventchallenge.infrastructure.adapter.output.persistence.jpa;

import com.muta.eventchallenge.domain.model.OperationalEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaOperationalEventRepository extends JpaRepository<OperationalEvent, Long> {
    
    @Query("SELECT e FROM OperationalEvent e WHERE e.license.id = :licenseId")
    List<OperationalEvent> findByLicenseId(@Param("licenseId") Long licenseId);
    
    @Query("SELECT e FROM OperationalEvent e WHERE e.warehouse.id = :warehouseId")
    List<OperationalEvent> findByWarehouseId(@Param("warehouseId") Long warehouseId);
}
