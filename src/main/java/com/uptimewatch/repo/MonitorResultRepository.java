package com.uptimewatch.repo;

import com.uptimewatch.domain.MonitorResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MonitorResultRepository extends JpaRepository<MonitorResult, Long> {
    List<MonitorResult> findByMonitorId(Long monitorId);
}
