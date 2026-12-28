package com.club.authservice.service;

import com.club.authservice.entity.Person;
import com.club.authservice.entity.Qr;
import com.club.authservice.exception.PersonException;
import com.club.authservice.exception.QrException;
import com.club.authservice.exception.UuidException;
import com.club.authservice.repository.QrRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QrService {

    private final QrRepository qrRepository;
    private final PersonService personService;

    public Qr findByUuid(UUID uuid) {
        Qr qr = qrRepository.findByUuid(uuid)
                .orElseThrow(() -> new UuidException("Неверный QR. Проход воспрещен"));

        if (qr.getUsedAt() != null || qr.getPerson().isDeleted()) {
            throw new UuidException("Неверный QR. Проход воспрещен");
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
    public Qr changeUuid(UUID uuid) {
        Qr qr = findByUuid(uuid);
        LocalDateTime usedAt = LocalDateTime.now();
        qr.usedFlag(usedAt);
        qrRepository.flush();
        return qrRepository.save(new Qr(UUID.randomUUID(), qr.getPerson(), usedAt));
    }

    @Transactional
    public Qr createQr(Long id) {
        Person person = personService.findById(id);

        if (person.isDeleted()) {
            throw new PersonException("Гость не найден. Проход воспрещен");
        }

        if (qrRepository.findByPersonIdAndUsedAtIsNull(id).isPresent()) {
            throw new QrException("QR-код уже активирован");
        }
        return createInitialQr(person);
    }

    public Page<Qr> findAll(Pageable pageable) {
        return qrRepository.findAll(pageable);
    }

    public Qr findById(Long id) {
        return qrRepository.findById(id)
                .orElseThrow(() -> new QrException("QR-код не найден. Проход воспрещен"));
    }

    @Transactional
    public Qr updateQr(Long id) {
        Qr qr = findById(id);
        if (qr.getUsedAt() != null) {
            throw new QrException("QR-код не найден. Проход воспрещен");
        }
        qr.usedFlag(LocalDateTime.now());
        qrRepository.flush();
        return createInitialQr(qr.getPerson());
    }

    @Transactional
    public void deleteQr(Long id) {
        Qr qr = findById(id);
        qrRepository.delete(qr);
    }
}