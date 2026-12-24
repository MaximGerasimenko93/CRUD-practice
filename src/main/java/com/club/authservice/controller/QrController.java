package com.club.authservice.controller;

import com.club.authservice.dto.*;
import com.club.authservice.entity.Person;
import com.club.authservice.entity.Qr;
import com.club.authservice.service.QrService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/qrs")
public class QrController {

    private final QrService qrService;

    @GetMapping
    public List<QrStatusResponse> findAll() {
        return qrService.findAll().stream()
                .map(qr -> new QrStatusResponse(
                        qr.getId(),
                        qr.getUuid(),
                        qr.getPerson().getId(),
                        qr.getCreatedAt(),
                        qr.getUsedAt()
                ))
                .toList();
    }

    @GetMapping(path = "{id}")
    public QrStatusResponse findById(@PathVariable Long id) {
        Qr byId = qrService.findById(id);
        UUID uuid = byId.getUuid();
        Person person = byId.getPerson();
        LocalDateTime createdAt = byId.getCreatedAt();
        LocalDateTime usedAt = byId.getUsedAt();
        return new QrStatusResponse(id, uuid, person.getId(), createdAt, usedAt);
    }

    @PutMapping(path = "{id}")
    public QrStatusResponse update(@PathVariable Long id) {
        Qr qr = qrService.updateQr(id);
        return new QrStatusResponse(qr.getId(), qr.getUuid(), qr.getPerson().getId(), qr.getCreatedAt(), qr.getUsedAt());
    }

    @PostMapping(path = "/entry")
    public QrResponse create(@Valid @RequestBody QrRequest request) {
        Qr qr = qrService.changeUuid(request.uuid());
        String name = qr.getPerson().getName();
        UUID uuid = qr.getUuid();
        return new QrResponse(name, uuid);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QrStatusResponse createQr(@Valid @RequestBody QrCreateRequest request) {
        Qr qr = qrService.createQr(request.personId());
        return new QrStatusResponse(qr.getId(), qr.getUuid(), qr.getPerson().getId(), qr.getCreatedAt(), qr.getUsedAt());
    }

    @DeleteMapping(path = "{id}")
    public ResponseEntity<Void> deleteQr(@PathVariable Long id) {
        qrService.deleteQr(id);
        return ResponseEntity.noContent().build();
    }
}
