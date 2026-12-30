package com.club.authservice.controller;

import com.club.authservice.dto.QrCreateRequest;
import com.club.authservice.dto.QrRequest;
import com.club.authservice.dto.QrResponse;
import com.club.authservice.dto.QrStatusResponse;
import com.club.authservice.dto.QrUpdateRequest;
import com.club.authservice.service.QrService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Validated
@RequestMapping(path = "api/qrs")
public class QrController {

    private final QrService qrService;

    @GetMapping
    public ResponseEntity<Page<QrStatusResponse>> findAll(Pageable pageable) {
        return ResponseEntity.ok(qrService.findAll(pageable));
    }

    @GetMapping(path = "{id}")
    public ResponseEntity<QrStatusResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(qrService.findById(id));
    }

    @PutMapping
    public ResponseEntity<QrStatusResponse> update(@Valid @RequestBody QrUpdateRequest request) {
        return ResponseEntity.ok(qrService.updateQr(request));
    }

    @PostMapping(path = "/entry")
    public ResponseEntity<QrResponse> entry(@Valid @RequestBody QrRequest request) {
        return ResponseEntity.ok(qrService.changeUuid(request.uuid()));
    }

    @PostMapping
    public ResponseEntity<QrStatusResponse> createQr(@Valid @RequestBody QrCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(qrService.createQr(request));
    }

    @DeleteMapping(path = "{id}")
    public ResponseEntity<Void> deleteQr(@PathVariable Long id) {
        qrService.deleteQr(id);
        return ResponseEntity.noContent().build();
    }
}