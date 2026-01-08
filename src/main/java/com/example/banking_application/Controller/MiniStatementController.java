package com.example.banking_application.Controller;
import com.example.banking_application.Service.MiniStatementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mini-statement")
@Tag(name = "Mini Statement", description = "API for generating and retrieving mini statements")
public class MiniStatementController {

    @Autowired
    private MiniStatementService miniStatementService;
    @Operation(summary = "Generate Mini Statement", description = "Generates and returns a mini statement for a given account number.")
    @GetMapping("/{accountNumber}")
    public ResponseEntity<byte[]> generateMiniStatement(@PathVariable String accountNumber) {
        byte[] pdfData = miniStatementService.generateMiniStatementPdf(accountNumber);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "MiniStatement.pdf");
        return new ResponseEntity<>(pdfData, headers, HttpStatus.OK);
    }
}
