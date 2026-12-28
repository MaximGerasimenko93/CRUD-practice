package com.club.authservice.controller;

import com.club.authservice.dto.QrCreateRequest;
import com.club.authservice.dto.QrRequest;
import com.club.authservice.dto.QrResponse;
import com.club.authservice.dto.QrStatusResponse;
import com.club.authservice.entity.Qr;
import com.club.authservice.mapper.QrMapper;
import com.club.authservice.service.QrService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/qrs")
public class QrController {

    private final QrService qrService;
    private final QrMapper qrMapper;

    @GetMapping
    public Page<QrStatusResponse> findAll(Pageable pageable) {
        Page<Qr> allQrs = qrService.findAll(pageable);
        return qrMapper.toStatusResponsePage(allQrs);
    }

    @GetMapping(path = "{id}")
    public QrStatusResponse findById(@PathVariable Long id) {
        Qr qr = qrService.findById(id);
        return qrMapper.toStatusResponse(qr);
    }

    @PutMapping(path = "{id}")
    public QrStatusResponse update(@PathVariable Long id) {
        Qr qr = qrService.updateQr(id);
        return qrMapper.toStatusResponse(qr);
    }

    @PostMapping(path = "/entry")
    public QrResponse create(@Valid @RequestBody QrRequest request) {
        Qr qr = qrService.changeUuid(request.uuid());
        return qrMapper.toResponse(qr);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QrStatusResponse createQr(@Valid @RequestBody QrCreateRequest request) {
        Qr qr = qrService.createQr(request.personId());
        return qrMapper.toStatusResponse(qr);
    }

    @DeleteMapping(path = "{id}")
    public ResponseEntity<Void> deleteQr(@PathVariable Long id) {
        qrService.deleteQr(id);
        return ResponseEntity.noContent().build();
    }
}