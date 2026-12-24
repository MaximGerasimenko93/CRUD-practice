package com.club.authservice.service;

import com.club.authservice.entity.Person;
import com.club.authservice.entity.Qr;
import com.club.authservice.exception.PersonException;
import com.club.authservice.exception.QrException;
import com.club.authservice.exception.UuidException;
import com.club.authservice.repository.QrRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QrService {

    private final QrRepository qrRepository;
    private final PersonService personService;

    public Qr findByUuid(UUID uuid) {
        Optional<Qr> qrByUuid = qrRepository.findByUuid(uuid);

        if (qrByUuid.isEmpty()) {
            throw new UuidException("Неверный QR. Проход воспрещен");
        }

        Qr qr = qrByUuid.get();
        if (qr.getUsedAt() != null || qr.getPerson().getDeleted()) {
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
        Qr byUuid = findByUuid(uuid);
        LocalDateTime usedAt = LocalDateTime.now();
        byUuid.usedFlag(usedAt);
        qrRepository.flush();
        return qrRepository.save(new Qr(UUID.randomUUID(), byUuid.getPerson(), usedAt));
    }

    @Transactional
    public Qr createQr(Long id) {
        Person byId = personService.findById(id);
        if (byId.getDeleted() == true) {
            throw new PersonException("Гость не найден. Проход воспрещен");
        }
        Optional<Qr> activeQr = qrRepository.findByPersonIdAndUsedAtIsNull(id);
        if (activeQr.isPresent()) {
            throw new QrException("QR-код уже активирован");
        }
        return createInitialQr(byId);
    }

    public List<Qr> findAll() {
        return qrRepository.findAll();
    }

    public Qr findById(Long id) {
        Optional<Qr> byId = qrRepository.findById(id);
        if (byId.isEmpty()) {
            throw new QrException("QR-код не найден. Проход воспрещен");
        }
        return byId.get();
    }

    @Transactional
    public Qr updateQr(Long id) {
        Qr byId = findById(id);
        if (byId.getUsedAt() != null) {
            throw new QrException("QR-код не найден. Проход воспрещен");
        }
        byId.usedFlag(LocalDateTime.now());
        qrRepository.flush();
        return createInitialQr(byId.getPerson());
    }

    @Transactional
    public void deleteQr(Long id) {
        Qr byId = findById(id);
        qrRepository.delete(byId);
    }
}
