package com.prj.apiroute.management.repository;

import com.prj.apiroute.management.entity.ControlPlaneAuditRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ControlPlaneAuditRecordRepository extends JpaRepository<ControlPlaneAuditRecord,Long> {
}
