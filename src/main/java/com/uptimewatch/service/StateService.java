package com.uptimewatch.service;

import com.uptimewatch.domain.Alert;
import com.uptimewatch.domain.Monitor;
import com.uptimewatch.domain.MonitorResult;
import com.uptimewatch.dto.AlertEvent;
import com.uptimewatch.repo.AlertRepository;
import com.uptimewatch.repo.MonitorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;

@Service
public class StateService {

    private final MonitorRepository monitorRepo;
    private final AlertRepository alertRepo;
    private final AlertPublisher publisher;

    // threshold: change when consecutive failures >= threshold
    private final int FAILURE_THRESHOLD = 2;

    public StateService(MonitorRepository monitorRepo,
                        AlertRepository alertRepo,
                        AlertPublisher publisher) {
        this.monitorRepo = monitorRepo;
        this.alertRepo = alertRepo;
        this.publisher = publisher;
    }

    /**
     * Called after each MonitorResult is saved.
     * Runs state-change detection and handles alert create + publish.
     */
    @Transactional
    public void evaluate(Monitor monitor, MonitorResult result) {
        boolean isFailure = detectFailure(monitor, result);
        String prior = monitor.getLastStatus() == null ? "UNKNOWN" : monitor.getLastStatus();
        long now = System.currentTimeMillis();

        // update last_check_at
        monitor.setLastCheckAt(now);

        if (isFailure) {
            // increment consecutive failures
            int cf = monitor.getConsecutiveFailures() == null ? 0 : monitor.getConsecutiveFailures();
            cf++;
            monitor.setConsecutiveFailures(cf);

            // if threshold crossed and previous was UP or UNKNOWN -> go to DOWN
            if (cf >= FAILURE_THRESHOLD && !"DOWN".equals(prior)) {
                monitor.setLastStatus("DOWN");
                monitorRepo.save(monitor); // persist status change
                // create alert record
                Alert alert = new Alert();
                alert.setMonitorId(monitor.getId());
                alert.setUserId(monitor.getUserId());
                alert.setType("DOWN");
                alert.setStatus("PENDING");
                alert.setCreatedAt(now);
                alertRepo.save(alert);

                // publish to Redis
                AlertEvent ev = new AlertEvent();
                ev.setMonitorId(monitor.getId());
                ev.setUserId(monitor.getUserId());
                ev.setType("DOWN");
                ev.setReason(result.getErrorMessage() != null ? result.getErrorMessage() : ("HTTP " + result.getStatusCode()));
                ev.setTimestamp(now);
                ev.setMeta(new HashMap<>());
                publisher.publish(ev);
            } else {
                monitorRepo.save(monitor);
            }
        } else {
            // success
            // reset consecutive failures
            monitor.setConsecutiveFailures(0);
            monitor.setLastOkAt(now);

            // if prior was DOWN -> resolved
            if ("DOWN".equals(prior)) {
                monitor.setLastStatus("UP");
                monitorRepo.save(monitor);

                // create RESOLVED alert record
                Alert alert = new Alert();
                alert.setMonitorId(monitor.getId());
                alert.setUserId(monitor.getUserId());
                alert.setType("RESOLVED");
                alert.setStatus("PENDING");
                alert.setCreatedAt(now);
                alertRepo.save(alert);

                // publish RESOLVED event
                AlertEvent ev = new AlertEvent();
                ev.setMonitorId(monitor.getId());
                ev.setUserId(monitor.getUserId());
                ev.setType("RESOLVED");
                ev.setReason("Monitor returned healthy");
                ev.setTimestamp(now);
                ev.setMeta(new HashMap<>());
                publisher.publish(ev);
            } else {
                monitorRepo.save(monitor);
            }
        }
    }

    private boolean detectFailure(Monitor m, MonitorResult r) {
        // null status => exception -> treat as failure
        if (r.getStatusCode() == null) return true;

        Integer expected = m.getExpectedStatus() == null ? 200 : m.getExpectedStatus();
        // treat mismatch as failure
        return !expected.equals(r.getStatusCode());
    }
}
