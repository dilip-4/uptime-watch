package com.uptimewatch.scheduler;

import com.uptimewatch.domain.Monitor;
import com.uptimewatch.domain.MonitorResult;
import com.uptimewatch.repo.MonitorRepository;
import com.uptimewatch.repo.MonitorResultRepository;
import com.uptimewatch.service.StateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Minimal HTTP check worker. Synchronous and blocking.
 * Replace or extend with async HTTP client for production.
 */
@Service
public class WorkerService {

    @Autowired
    private MonitorResultRepository resultRepo;

    @Autowired
    private MonitorRepository monitorRepo;

    @Autowired
    private StateService stateService;


    public void runCheck(Monitor m) {
        long start = System.currentTimeMillis();
        MonitorResult r = new MonitorResult();
        r.setMonitorId(m.getId());
        r.setCreatedAt(System.currentTimeMillis());
        try {
            URL url = new URL(m.getUrl());
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod(m.getMethod() == null ? "GET" : m.getMethod());
            con.setConnectTimeout(m.getTimeoutMs() == null ? 5000 : m.getTimeoutMs());
            con.setReadTimeout(m.getTimeoutMs() == null ? 5000 : m.getTimeoutMs());
            con.connect();
            int status = con.getResponseCode();
            long latency = System.currentTimeMillis() - start;
            r.setStatusCode(status);
            r.setLatencyMs(latency);
            r.setErrorMessage(null);
        } catch (Exception ex) {
            long latency = System.currentTimeMillis() - start;
            r.setStatusCode(null);
            r.setLatencyMs(latency);
            r.setErrorMessage(ex.getMessage());
        }
        resultRepo.save(r);

        Monitor fresh = monitorRepo.findById(m.getId()).orElse(m);

    // call state evaluation
        stateService.evaluate(fresh, r);
    }
}
