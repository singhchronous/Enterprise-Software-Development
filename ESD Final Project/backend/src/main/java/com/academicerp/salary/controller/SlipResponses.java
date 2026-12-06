package com.academicerp.salary.controller;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.academicerp.salary.service.SalaryService.Slip;

/** Builds the download response for a salary slip PDF. */
final class SlipResponses {

    private SlipResponses() {
    }

    static ResponseEntity<byte[]> pdf(Slip slip) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(slip.fileName()).build().toString())
                .body(slip.pdf());
    }
}
