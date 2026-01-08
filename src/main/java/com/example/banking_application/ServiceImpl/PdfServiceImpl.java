package com.example.banking_application.ServiceImpl;
import com.example.banking_application.Service.PdfService;
import org.springframework.stereotype.Service;
import com.example.banking_application.Entity.Transaction;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import java.util.List;
import java.io.ByteArrayOutputStream;

@Service
public class PdfServiceImpl implements PdfService {
    public byte[] generateMiniStatement(List<Transaction> transactions, String customerName) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
            Paragraph title = new Paragraph("Mini Statement", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph("\nCustomer Name: " + customerName + "\n\n"));
            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);
            table.setSpacingAfter(10f);
            addTableHeader(table, "Date");
            addTableHeader(table, "Type");
            addTableHeader(table, "Amount");
            addTableHeader(table, "Mode");
            addTableHeader(table, "Balance");
            for (Transaction transaction : transactions) {
                table.addCell(transaction.getTransactionDate().toString());
                table.addCell(transaction.getTransactionType().toString());
                table.addCell(transaction.getAmount().toString());
                table.addCell(transaction.getTransactionMode().toString());
                table.addCell(transaction.getBalanceAfterTransaction().toString());
            }
            document.add(table);
            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF", e);
        }
    }

    private void addTableHeader(PdfPTable table, String columnTitle) {
        PdfPCell header = new PdfPCell();
        header.setBackgroundColor(BaseColor.LIGHT_GRAY);
        header.setHorizontalAlignment(Element.ALIGN_CENTER);
        header.setPhrase(new Phrase(columnTitle));
        table.addCell(header);
    }
}