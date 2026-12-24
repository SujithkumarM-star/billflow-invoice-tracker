package com.billflow.billflow.service;

import com.billflow.billflow.model.Client;
import com.billflow.billflow.model.Invoice;
import com.billflow.billflow.model.InvoiceItem;
import com.billflow.billflow.repository.ClientRepository;
import com.billflow.billflow.repository.InvoiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class InvoiceService {
    private final InvoiceRepository invoiceRepo;
    private final ClientRepository clientRepo;

    public InvoiceService(InvoiceRepository invoiceRepo, ClientRepository clientRepo) {
        this.invoiceRepo = invoiceRepo;
        this.clientRepo = clientRepo;
    }

    @Transactional
    public Invoice createInvoice(Long clientId, Invoice invoice) {
        Client client = clientRepo.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client not found"));
        invoice.setClient(client);

        if (invoice.getIssueDate() == null) invoice.setIssueDate(LocalDate.now());
        if (invoice.getDueDate() == null) invoice.setDueDate(invoice.getIssueDate().plusDays(15));

        double subtotal = 0.0;
        for (InvoiceItem item : invoice.getItems()) {
            item.setInvoice(invoice);
            subtotal += item.getQuantity() * item.getUnitPrice();
        }

        double tax = subtotal * (invoice.getGstRate() / 100.0);
        invoice.setSubtotal(subtotal);
        invoice.setTaxAmount(tax);
        invoice.setTotalAmount(subtotal + tax);
        if (invoice.getStatus() == null || invoice.getStatus().isBlank()) {
            invoice.setStatus("SENT");
        }
        return invoiceRepo.save(invoice);
    }
    public Invoice getInvoiceById(Long id) {
        return invoiceRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));
    }
    public List<Invoice> getAllInvoices() {
        List<Invoice> list = invoiceRepo.findAll();
        LocalDate today = LocalDate.now();
        for (Invoice inv : list) {
            if (!"PAID".equals(inv.getStatus()) && inv.getDueDate() != null && inv.getDueDate().isBefore(today)) {
                inv.setStatus("OVERDUE");
            }
        }
        return list;
    }

    public Invoice markAsPaid(Long id) {
        Invoice inv = invoiceRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));
        inv.setStatus("PAID");
        return invoiceRepo.save(inv);
    }

    public Map<String, Double> getDashboardSummary() {
        double billed = invoiceRepo.sumTotalBilled();
        double collected = invoiceRepo.sumTotalCollected();
        return Map.of(
                "totalBilled", billed,
                "totalCollected", collected,
                "pendingDues", billed - collected
        );
    }
}
