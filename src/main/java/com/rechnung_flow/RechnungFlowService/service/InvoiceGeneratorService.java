package com.rechnung_flow.RechnungFlowService.service;

import com.rechnung_flow.RechnungFlowService.model.enteties.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
public class InvoiceGeneratorService {

    private final WorkLogService workLogService;
    private final CleaningObjectService cleaningObjectService;
    private final InvoiceService invoiceService;

    public InvoiceGeneratorService(
            WorkLogService workLogService,
            CleaningObjectService cleaningObjectService,
            InvoiceService invoiceService
    ) {
        this.workLogService = workLogService;
        this.cleaningObjectService = cleaningObjectService;
        this.invoiceService = invoiceService;
    }

    // Generate invoice for a specific cleaning object

    @Transactional
    public Invoice generateInvoiceForTheObject(
            Long objectId,
            LocalDate from,
            LocalDate to
    ) {

        CleaningObject object = cleaningObjectService
                .getCleaningObjectById(objectId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Cleaning object not found"
                        ));

        if (from == null || to == null || from.isAfter(to)) {
            throw new IllegalArgumentException(
                    "Invalid date range"
            );
        }

        Client client = object.getClient();

        if (client == null) {
            throw new IllegalArgumentException(
                    "Cleaning object has no client"
            );
        }

        List<WorkLog> logs = workLogService
                .findByObjectAndPeriod(object, from, to)
                .stream()
                .filter(log -> log.isApproved())
                .toList();

        if (logs.isEmpty()) {
            throw new IllegalArgumentException(
                    "No approved work logs found for this period"
            );
        }

        List<Long> workLogIds = logs.stream()
                .map(WorkLog::getId)
                .toList();

        return generateInvoice(client.getId(), workLogIds);
    }

    // Generate invoice for a client

    @Transactional
    public Invoice generateInvoice(
            Long clientId,
            List<Long> workLogIds
    ) {

        if (clientId == null) {
            throw new IllegalArgumentException(
                    "Client must be selected"
            );
        }

        if (workLogIds == null || workLogIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "No work logs selected"
            );
        }

        List<Long> uniqueIds = workLogIds.stream()
                .distinct()
                .toList();

        List<WorkLog> logs =
                workLogService.findAllByIds(uniqueIds);

        if (logs.size() != uniqueIds.size()) {
            throw new IllegalArgumentException(
                    "Some work logs were not found"
            );
        }

        // Validate work logs

        for (WorkLog log : logs) {

            if (!log.isApproved()) {
                throw new IllegalArgumentException(
                        "Work log is not approved: " + log.getId()
                );
            }

            if (log.getCleaningObject() == null ||
                    log.getCleaningObject().getClient() == null) {

                throw new IllegalArgumentException(
                        "Work log has no assigned client"
                );
            }

            if (!clientId.equals(
                    log.getCleaningObject().getClient().getId()
            )) {
                throw new IllegalArgumentException(
                        "Work logs belong to different clients"
                );
            }

            if (log.getHours() == null ||
                    log.getHours().compareTo(BigDecimal.ZERO) <= 0) {

                throw new IllegalArgumentException(
                        "Invalid working hours"
                );
            }
        }

        Client client = logs.get(0)
                .getCleaningObject()
                .getClient();

        // Group work logs by cleaning object

        Map<CleaningObject, List<WorkLog>> groupedLogs =
                logs.stream()
                        .collect(Collectors.groupingBy(
                                WorkLog::getCleaningObject
                        ));

        // Create invoice

        Invoice invoice = invoiceService.createInvoice(client);

        invoice.setWorkLogs(logs);

        // Create invoice items

        for (Map.Entry<CleaningObject, List<WorkLog>> entry
                : groupedLogs.entrySet()) {

            CleaningObject object = entry.getKey();

            List<WorkLog> objectLogs = entry.getValue();

            BigDecimal totalHours = objectLogs.stream()
                    .map(WorkLog::getHours)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal hourlyRate = object.getHourlyRate();

            if (hourlyRate == null ||
                    hourlyRate.compareTo(BigDecimal.ZERO) <= 0) {

                throw new IllegalArgumentException(
                        "Invalid hourly rate for object: "
                                + object.getName()
                );
            }

            String description =
                    "Cleaning service: " + object.getName();

            InvoiceItem item = new InvoiceItem(
                    description,
                    totalHours,
                    hourlyRate
            );

            invoice.addItem(item);
        }

        // Save invoice

        return invoiceService.save(invoice);
    }
}