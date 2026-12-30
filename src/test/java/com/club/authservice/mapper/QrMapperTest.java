package com.club.authservice.mapper;

import com.club.authservice.dto.QrResponse;
import com.club.authservice.dto.QrStatusResponse;
import com.club.authservice.entity.Person;
import com.club.authservice.entity.Qr;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class QrMapperTest {

    private QrMapper qrMapper;
    private Person person;
    private Qr qr;
    private UUID uuid;
    private LocalDateTime createdAt;
    private LocalDateTime usedAt;

    @BeforeEach
    void setUpQr() {
        qrMapper = new QrMapper();

        person = new Person("Иван Иванов", 30);
        ReflectionTestUtils.setField(person, "id", 1L);

        uuid = UUID.randomUUID();
        createdAt = LocalDateTime.now();
        usedAt = createdAt.plusMinutes(10);

        qr = new Qr(uuid, person, createdAt);
        ReflectionTestUtils.setField(qr, "id", 1L);
    }

    @Test
    void testReturningQrStatusResponse() {
        qr.usedFlag(usedAt);

        QrStatusResponse result = qrMapper.toStatusResponse(qr);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.uuid()).isEqualTo(uuid);
        assertThat(result.personId()).isEqualTo(1L);
        assertThat(result.createdAt()).isEqualTo(createdAt);
        assertThat(result.usedAt()).isEqualTo(usedAt);
    }

    @Test
    void testReturningQrResponse() {
        QrResponse result = qrMapper.toResponse(qr);

        assertThat(result.name()).isEqualTo(person.getName());
        assertThat(result.uuid()).isEqualTo(uuid);
    }

    @Test
    void testReturningPageWithQrs() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Qr> qrPage = new PageImpl<>(List.of(qr), pageable, 1);

        Page<QrStatusResponse> result = qrMapper.toStatusResponsePage(qrPage);

        assertThat(result.getContent()).containsExactly(
                new QrStatusResponse(1L, uuid, 1L, createdAt, null)
        );
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getNumber()).isZero();
        assertThat(result.getSize()).isEqualTo(10);
    }
}