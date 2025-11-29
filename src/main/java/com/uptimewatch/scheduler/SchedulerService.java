package com.uptimewatch.scheduler;

import com.uptimewatch.domain.Monitor;
import com.uptimewatch.repo.MonitorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Simple scheduler that runs every 30 seconds and enqueues checks.
 * Replace enqueue logic with Redis Streams or your queue.
 */
@Service
public class SchedulerService {

    @Autowired
    private MonitorRepository monitorRepo;

    @Autowired
    private WorkerService workerService;

    @Scheduled(fixedRateString = "${app.scheduler.fixed-rate-ms:30000}")
    public void enqueueChecks() {
        List<Monitor> monitors = monitorRepo.findAll();
        for (Monitor m : monitors) {
            if (Boolean.TRUE.equals(m.getEnabled())) {
                //Later replace with queue enqueue.
                workerService.runCheck(m);
            }
        }
    }
}
