package com.rechnung_flow.RechnungFlowService.service;

import com.rechnung_flow.RechnungFlowService.model.dto.WorkLogRequest;
import com.rechnung_flow.RechnungFlowService.model.enteties.CleaningObject;
import com.rechnung_flow.RechnungFlowService.model.enteties.Employee;
import com.rechnung_flow.RechnungFlowService.model.enteties.WorkLog;
import com.rechnung_flow.RechnungFlowService.repositories.CleaningObjectRepository;
import com.rechnung_flow.RechnungFlowService.repositories.EmployeeRepository;
import com.rechnung_flow.RechnungFlowService.repositories.WorkLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class WorkLogService {

    private final WorkLogRepository workLogRepository;
    private final EmployeeRepository employeeRepository;
    private final CleaningObjectRepository cleaningObjectRepository;

    public WorkLogService(
            WorkLogRepository workLogRepository,
            EmployeeRepository employeeRepository,
            CleaningObjectRepository cleaningObjectRepository
    ) {
        this.workLogRepository = workLogRepository;
        this.employeeRepository = employeeRepository;
        this.cleaningObjectRepository = cleaningObjectRepository;
    }

    public List<WorkLog> getAllWorkLogs() {
        return workLogRepository.findAll();
    }

    public Optional<WorkLog> getWorkLogById(Long id) {
        return workLogRepository.findById(id);
    }

    public WorkLog createWorkLog(WorkLogRequest request) {

        Employee employee = employeeRepository
                .findById(request.getEmployeeId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Employee mit ID "
                                        + request.getEmployeeId()
                                        + " wurde nicht gefunden."
                        )
                );

        CleaningObject cleaningObject = cleaningObjectRepository
                .findById(request.getCleaningObjectId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "CleaningObject mit ID "
                                        + request.getCleaningObjectId()
                                        + " wurde nicht gefunden."
                        )
                );

        WorkLog workLog = new WorkLog();

        workLog.setEmployee(employee);
        workLog.setCleaningObject(cleaningObject);
        workLog.setDate(request.getWorkDate());
        workLog.setHours(request.getHours());
        workLog.setDescription(request.getDescription());
        workLog.setApproved(false);

        return workLogRepository.save(workLog);
    }

    public List<WorkLog> findByObjectAndPeriod(
            CleaningObject cleaningObject,
            LocalDate from,
            LocalDate to
    ) {
        return workLogRepository
                .findByCleaningObjectAndDateBetween(
                        cleaningObject,
                        from,
                        to
                );
    }

    public WorkLog updateWorkLog(Long id, WorkLogRequest request){
        WorkLog workLog = workLogRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Worklog not found with id: " + id));

        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(()->
                        new RuntimeException("Employee not found"));

        CleaningObject cleaningObject = cleaningObjectRepository.findById(request.getCleaningObjectId())
                .orElseThrow(()->
                        new RuntimeException("Cleaning Object not found"));

        workLog.setEmployee(employee);
        workLog.setCleaningObject(cleaningObject);
        workLog.setDate(request.getWorkDate());
        workLog.setHours(request.getHours());
        workLog.setDescription(request.getDescription());
        workLog.setApproved(request.isApproved());

        System.out.println("Request approved: " + request.isApproved());
        System.out.println("Request approved: " + workLog.isApproved());

        return workLogRepository.save(workLog);
    }

    public void deleteWorkLog(Long id){
        workLogRepository.deleteById(id);
    }

    public List<WorkLog> findAllByIds(List<Long>ids){
        return workLogRepository.findAllById(ids);
    }
}