package com.example.uwowgo.repository;

import com.example.uwowgo.entity.ShipmentTrace;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShipmentTraceRepository extends JpaRepository<ShipmentTrace, Long> {
    List<ShipmentTrace> findByShipmentIdOrderByTraceTimeAscIdAsc(Long shipmentId);

    List<ShipmentTrace> findByShipmentIdInOrderByTraceTimeAscIdAsc(Collection<Long> shipmentIds);
}
