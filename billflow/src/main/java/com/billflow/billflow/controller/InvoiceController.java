package com.billflow.billflow.controller;

import com.billflow.billflow.model.Invoice;
import com.billflow.billflow.service.InvoiceService;
import com.billflow.billflow.service.PdfService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class InvoiceController {
    private final InvoiceService invoiceService;
    private final PdfService pdfService;

    public InvoiceController(InvoiceService invoiceService, PdfService pdfService) {
        this.invoiceService = invoiceService;
        this.pdfService = pdfService;
    }

    @PostMapping("/invoices/{clientId}")
    public Invoice createInvoice(@PathVariable Long clientId, @RequestBody Invoice invoice) {
        return invoiceService.createInvoice(clientId, invoice);
    }

    @GetMapping("/invoices")
    public List<Invoice> getAllInvoices() {
        return invoiceService.getAllInvoices();
    }

    @PatchMapping("/invoices/{id}/pay")
    public Invoice markPaid(@PathVariable Long id) {
        return invoiceService.markAsPaid(id);
    }

    @GetMapping("/dashboard")
    public Map<String, Double> getDashboard() {
        return invoiceService.getDashboardSummary();
    }

    @GetMapping("/invoices/{id}/pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        Invoice inv = invoiceService.getInvoiceById(id);
        byte[] pdf = pdfService.generateInvoicePdf(inv);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=invoice-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}