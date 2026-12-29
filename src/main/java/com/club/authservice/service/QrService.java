package com.club.authservice.service;

import com.club.authservice.dto.QrCreateRequest;
import com.club.authservice.dto.QrResponse;
import com.club.authservice.dto.QrStatusResponse;
import com.club.authservice.dto.QrUpdateRequest;
import com.club.authservice.entity.Person;
import com.club.authservice.entity.Qr;
import com.club.authservice.exception.PersonException;
import com.club.authservice.exception.QrException;
import com.club.authservice.mapper.QrMapper;
import com.club.authservice.repository.PersonRepository;
import com.club.authservice.repository.QrRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QrService {

    private final QrRepository qrRepository;
    private final QrMapper qrMapper;
    private final PersonRepository personRepository;

    public Qr findByUuid(UUID uuid) {
        Qr qr = qrRepository.findByUuid(uuid)
                .orElseThrow(() -> new QrException("Неверный QR. Проход воспрещен", HttpStatus.FORBIDDEN));

        if (qr.getUsedAt() != null || qr.getPerson().isDeleted()) {
            throw new QrException("Неверный QR. Проход воспрещен", HttpStatus.FORBIDDEN);
        }

        return qr;
    }

    @Transactional
    public Qr createInitialQr(Person person) {
        UUID uuid = UUID.randomUUID();
        LocalDateTime createdAt = LocalDateTime.now();

        return qrRepository.save(new Qr(uuid, person, createdAt));
    }

    @Transactional
    public QrResponse changeUuid(UUID uuid) {
        Qr qr = findByUuid(uuid);

        LocalDateTime usedAt = LocalDateTime.now();
        qr.usedFlag(usedAt);
        qrRepository.flush();

        Qr newQr = qrRepository.save(new Qr(UUID.randomUUID(), qr.getPerson(), usedAt));

        return qrMapper.toResponse(newQr);
    }

    @Transactional
    public QrStatusResponse createQr(QrCreateRequest request) {
        Person person = personRepository.findByIdAndDeletedIsFalse(request.personId())
                .orElseThrow(() -> new PersonException("Гость не найден. Проход воспрещен", HttpStatus.NOT_FOUND));

        if (qrRepository.findByPersonIdAndUsedAtIsNull(person.getId()).isPresent()) {
            throw new QrException("QR-код уже активирован", HttpStatus.CONFLICT);
        }

        return qrMapper.toStatusResponse(createInitialQr(person));
    }

    public Page<QrStatusResponse> findAll(Pageable pageable) {
        Page<Qr> allQrs = qrRepository.findAll(pageable);
        return qrMapper.toStatusResponsePage(allQrs);
    }

    public QrStatusResponse findById(Long id) {
        Qr qr = qrRepository.findById(id)
                .orElseThrow(() -> new QrException("QR-код не найден. Проход воспрещен", HttpStatus.NOT_FOUND));

        return qrMapper.toStatusResponse(qr);
    }

    @Transactional
    public QrStatusResponse updateQr(QrUpdateRequest request) {
        Qr qr = qrRepository.findById(request.id())
                .orElseThrow(() -> new QrException("QR-код не найден. Проход воспрещен", HttpStatus.NOT_FOUND));

        if (qr.getUsedAt() != null) {
            throw new QrException("QR-код не найден. Проход воспрещен", HttpStatus.NOT_FOUND);
        }

        qr.usedFlag(LocalDateTime.now());
        qrRepository.flush();

        return qrMapper.toStatusResponse(createInitialQr(qr.getPerson()));
    }

    @Transactional
    public void deleteQr(Long id) {
        Qr qr = qrRepository.findById(id)
                .orElseThrow(() -> new QrException("QR-код не найден. Проход воспрещен", HttpStatus.NOT_FOUND));

        qrRepository.delete(qr);
    }
}