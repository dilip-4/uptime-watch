package com.uptimewatch.api;

import com.uptimewatch.domain.Monitor;
import com.uptimewatch.dto.MonitorCreateRequest;
import com.uptimewatch.repo.MonitorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/monitors")
public class MonitorController {

    @Autowired
    private MonitorRepository monitorRepo;

    @PostMapping
    public ResponseEntity<Monitor> create(@RequestBody MonitorCreateRequest req) {
        if (req.getUrl() == null || req.getName() == null) {
            return ResponseEntity.badRequest().build();
        }

        Monitor m = new Monitor();
        m.setName(req.getName());
        m.setUrl(req.getUrl());
        m.setMethod(req.getMethod() == null ? "GET" : req.getMethod());
        m.setExpectedStatus(req.getExpectedStatus() == null ? 200 : req.getExpectedStatus());
        m.setTimeoutMs(req.getTimeoutMs() == null ? 5000 : req.getTimeoutMs());
        m.setIntervalSec(req.getIntervalSec() == null ? 60 : req.getIntervalSec());
        m.setEnabled(true);
        m.setCreatedAt(System.currentTimeMillis());
        // TODO: set userId from JWT. For now use null/0
        m.setUserId(0L);

        Monitor saved = monitorRepo.save(m);
        return ResponseEntity.ok(saved);
    }

    @GetMapping
    public ResponseEntity<List<Monitor>> list() {
        List<Monitor> list = monitorRepo.findAll();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Monitor> get(@PathVariable("id") Long id) {
        return monitorRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
