package com.billflow.billflow.service;

import com.billflow.billflow.model.Invoice;
import com.billflow.billflow.model.InvoiceItem;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

@Service
public class PdfService {

    public byte[] generateInvoicePdf(Invoice inv) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document();
        PdfWriter.getInstance(doc, out);
        doc.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
        Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);

        doc.add(new Paragraph("BILLFLOW - TAX INVOICE", titleFont));
        doc.add(new Paragraph("Invoice #" + inv.getId() + "   |   Status: " + inv.getStatus()));
        doc.add(new Paragraph("Issue Date: " + inv.getIssueDate() + "   |   Due Date: " + inv.getDueDate()));
        doc.add(new Paragraph(" "));

        doc.add(new Paragraph("Billed To: " + inv.getClient().getName(), boldFont));
        doc.add(new Paragraph("Email: " + inv.getClient().getEmail()));
        if (inv.getClient().getGstin() != null && !inv.getClient().getGstin().isBlank()) {
            doc.add(new Paragraph("GSTIN: " + inv.getClient().getGstin()));
        }
        doc.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.addCell("Description");
        table.addCell("Qty");
        table.addCell("Unit Price");
        table.addCell("Amount");

        for (InvoiceItem item : inv.getItems()) {
            table.addCell(item.getDescription());
            table.addCell(String.valueOf(item.getQuantity()));
            table.addCell(String.format("Rs. %.2f", item.getUnitPrice()));
            table.addCell(String.format("Rs. %.2f", item.getQuantity() * item.getUnitPrice()));
        }
        doc.add(table);

        doc.add(new Paragraph(" "));
        doc.add(new Paragraph(String.format("Subtotal: Rs. %.2f", inv.getSubtotal())));
        doc.add(new Paragraph(String.format("GST (%.0f%%): Rs. %.2f", inv.getGstRate(), inv.getTaxAmount())));
        doc.add(new Paragraph(String.format("Grand Total: Rs. %.2f", inv.getTotalAmount()), boldFont));

        doc.close();
        return out.toByteArray();
    }
}