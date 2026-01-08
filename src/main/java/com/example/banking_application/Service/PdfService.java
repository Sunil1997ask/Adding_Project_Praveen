package com.example.banking_application.Service;
import com.example.banking_application.Entity.Transaction;
import java.util.List;

public interface PdfService {

    byte[] generateMiniStatement(List<Transaction> transactions, String customerName);
}





































//        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
//            Document document = new Document();
//            PdfWriter.getInstance(document, out);
//            document.open();
//
//            Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
//            Paragraph title = new Paragraph("Mini Statement", titleFont);
//            title.setAlignment(Element.ALIGN_CENTER);
//            document.add(title);
//
//            document.add(new Paragraph("\nCustomer Name: " + customerName + "\n\n"));
//
//            PdfPTable table = new PdfPTable(5);
//            table.setWidthPercentage(100);
//            table.setSpacingBefore(10f);
//            table.setSpacingAfter(10f);
//
//            addTableHeader(table, "Date");
//            addTableHeader(table, "Type");
//            addTableHeader(table, "Amount");
//            addTableHeader(table, "Mode");
//            addTableHeader(table, "Balance");
//
//            for (Transaction transaction : transactions) {
//                table.addCell(transaction.getTransactionDate().toString());
//                table.addCell(transaction.getTransactionType().toString());
//                table.addCell(transaction.getAmount().toString());
//                table.addCell(transaction.getTransactionMode().toString());
//                table.addCell(transaction.getBalanceAfterTransaction().toString());
//            }
//
//            document.add(table);
//            document.close();
//
//            return out.toByteArray();
//        } catch (Exception e) {
//            throw new RuntimeException("Error generating PDF", e);
//        }
//    }
//
//    private void addTableHeader(PdfPTable table, String columnTitle) {
//        PdfPCell header = new PdfPCell();
//        header.setBackgroundColor(BaseColor.LIGHT_GRAY);
//        header.setHorizontalAlignment(Element.ALIGN_CENTER);
//        header.setPhrase(new Phrase(columnTitle));
//        table.addCell(header);
//    }































// Below this version for itextpdf 7. versions i changed the pom file and code for this

//package com.example.banking_application.Service;
//
//import com.example.banking_application.Entity.Transaction;
//import com.itextpdf.kernel.pdf.PdfDocument;
//import com.itextpdf.kernel.pdf.PdfWriter;
//import com.itextpdf.layout.Document;
//import com.itextpdf.layout.element.Paragraph;
//import com.itextpdf.layout.element.Table;
//import org.springframework.stereotype.Service;
//
//import java.io.ByteArrayOutputStream;
//import java.util.List;
//
//@Service
//public class PdfService {
//
//    public byte[] generateMiniStatement(List<Transaction> transactions, String customerName) {
//        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
//            PdfWriter writer = new PdfWriter(out);
//            PdfDocument pdf = new PdfDocument(writer);
//            Document document = new Document(pdf);
//
//            document.add(new Paragraph("Mini Statement"));
//            document.add(new Paragraph("Customer Name: " + customerName));
//
//            // Table headers
//            Table table = new Table(5);
//            table.addCell("Date");
//            table.addCell("Type");
//            table.addCell("Amount");
//            table.addCell("Mode");
//            table.addCell("Balance");
//
//            for (Transaction transaction : transactions) {
//                table.addCell(transaction.getTransactionDate().toString());
//                table.addCell(transaction.getTransactionType().toString());
//                table.addCell(transaction.getAmount().toString());
//                table.addCell(transaction.getTransactionMode().toString());
//                table.addCell(transaction.getBalanceAfterTransaction().toString());
//            }
//
//            document.add(table);
//            document.close();
//
//            return out.toByteArray();
//        } catch (Exception e) {
//            throw new RuntimeException("Error generating PDF", e);
//        }
//    }
//}













