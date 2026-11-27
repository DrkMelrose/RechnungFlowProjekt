package com.rechnung_flow.RechnungFlowService.controller;

import com.rechnung_flow.RechnungFlowService.model.enteties.WorkLog;
import com.rechnung_flow.RechnungFlowService.service.WorkLogService;
import org.springframework.web.bind.annotation.*;
import com.rechnung_flow.RechnungFlowService.model.dto.WorkLogRequest;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/worklogs")
@CrossOrigin(origins = "http://localhost:5173")
public class WorkLogController {
    private final WorkLogService workLogService;

    public WorkLogController(WorkLogService workLogService){
        this.workLogService = workLogService;
    }

    @GetMapping
    public List<WorkLog> getAllWorkLogs(){
        return workLogService.getAllWorkLogs();
    }

    @GetMapping("/{id}")
    public Optional<WorkLog> getWorkLogById(@PathVariable Long id){
        return workLogService.getWorkLogById(id);
    }

    @PostMapping
    public WorkLog createWorkLog(@RequestBody WorkLogRequest request){
        return workLogService.createWorkLog(request);
    }

    @PutMapping("/{id}")
    public WorkLog updateWorklog(
            @PathVariable Long id,
            @RequestBody WorkLogRequest request
    ){
        return workLogService.updateWorkLog(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteWorkLog(
            @PathVariable Long id
    ){
        workLogService.deleteWorkLog(id);
    }
}
