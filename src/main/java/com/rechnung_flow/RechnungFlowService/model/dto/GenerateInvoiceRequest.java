package com.rechnung_flow.RechnungFlowService.model.dto;
import java.util.List;

public record GenerateInvoiceRequest (
    Long clientId,
    List <Long> workLogIds
){}
