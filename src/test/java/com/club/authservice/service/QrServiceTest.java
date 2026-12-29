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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class QrServiceTest {

    @Mock
    private QrRepository qrRepository;

    @Mock
    private QrMapper qrMapper;

    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private QrService qrService;

    private Person person;
    private Qr qr;
    private UUID uuid;

    @BeforeEach
    void setUpQr() {
        person = new Person("Иван Иванов", 30);
        ReflectionTestUtils.setField(person, "id", 1L);

        uuid = UUID.randomUUID();
        qr = new Qr(uuid, person, LocalDateTime.now());
    }

    @Test
    void testFindByUuidIfQrPresent() {
        when(qrRepository.findByUuid(uuid)).thenReturn(Optional.of(qr));

        Qr result = qrService.findByUuid(uuid);

        assertThat(result).isEqualTo(qr);
        verify(qrRepository).findByUuid(uuid);
    }

    @Test
    void testFindByUuidIfQrIsNotPresent() {
        when(qrRepository.findByUuid(uuid)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> qrService.findByUuid(uuid))
                .isInstanceOf(QrException.class)
                .hasMessage("Неверный QR. Проход воспрещен")
                .extracting("status")
                .isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void testFindByUuidIfQrIsUsed() {
        qr.usedFlag(LocalDateTime.now());

        when(qrRepository.findByUuid(uuid))
                .thenReturn(Optional.of(qr));

        assertThatThrownBy(() -> qrService.findByUuid(uuid))
                .isInstanceOf(QrException.class)
                .hasMessage("Неверный QR. Проход воспрещен")
                .extracting("status")
                .isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void testFindByUuidIfPersonIsDeleted() {
        person.setDeleted(true);

        when(qrRepository.findByUuid(uuid)).thenReturn(Optional.of(qr));

        assertThatThrownBy(() -> qrService.findByUuid(uuid))
                .isInstanceOf(QrException.class)
                .hasMessage("Неверный QR. Проход воспрещен")
                .extracting("status")
                .isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void testChangeUuid() {
        when(qrRepository.findByUuid(uuid)).thenReturn(Optional.of(qr));
        when(qrRepository.save(any(Qr.class))).thenAnswer(calling -> calling.getArgument(0));

        UUID newUuid = UUID.randomUUID();
        QrResponse response = new QrResponse("Иван Иванов", newUuid);

        when(qrMapper.toResponse(any(Qr.class))).thenReturn(response);

        QrResponse result = qrService.changeUuid(uuid);

        assertThat(qr.getUsedAt()).isNotNull();
        assertThat(result).isEqualTo(response);

        verify(qrRepository).findByUuid(uuid);
        verify(qrRepository).flush();

        verify(qrRepository).save(argThat(savedQr -> !savedQr.getUuid().equals(uuid)
                && savedQr.getPerson().equals(person) && savedQr.getCreatedAt() != null));

        verify(qrMapper).toResponse(any(Qr.class));
    }

    @Test
    void testCreateQr() {
        QrCreateRequest request = new QrCreateRequest(1L);

        when(personRepository.findByIdAndDeletedIsFalse(1L)).thenReturn(Optional.of(person));
        when(qrRepository.findByPersonIdAndUsedAtIsNull(1L)).thenReturn(Optional.empty());
        when(qrRepository.save(any(Qr.class))).thenAnswer(invocation -> invocation.getArgument(0));

        QrStatusResponse response = new QrStatusResponse(1L, UUID.randomUUID(), 1L, LocalDateTime.now(), null);

        when(qrMapper.toStatusResponse(any(Qr.class))).thenReturn(response);

        QrStatusResponse result = qrService.createQr(request);

        assertThat(result).isEqualTo(response);

        verify(personRepository).findByIdAndDeletedIsFalse(1L);
        verify(qrRepository).findByPersonIdAndUsedAtIsNull(1L);
        verify(qrRepository).save(any(Qr.class));
        verify(qrMapper).toStatusResponse(any(Qr.class));
    }

    @Test
    void testCreateQrIfPersonIsNotPresent() {
        QrCreateRequest request = new QrCreateRequest(1L);

        when(personRepository.findByIdAndDeletedIsFalse(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> qrService.createQr(request))
                .isInstanceOf(PersonException.class)
                .hasMessage("Гость не найден. Проход воспрещен")
                .extracting("status")
                .isEqualTo(HttpStatus.NOT_FOUND);

        verify(qrRepository, never()).save(any(Qr.class));
    }

    @Test
    void testCreateQrIfQrIsAlreadyActivated() {
        QrCreateRequest request = new QrCreateRequest(1L);

        when(personRepository.findByIdAndDeletedIsFalse(1L)).thenReturn(Optional.of(person));
        when(qrRepository.findByPersonIdAndUsedAtIsNull(1L)).thenReturn(Optional.of(qr));

        assertThatThrownBy(() -> qrService.createQr(request))
                .isInstanceOf(QrException.class)
                .hasMessage("QR-код уже активирован")
                .extracting("status")
                .isEqualTo(HttpStatus.CONFLICT);

        verify(qrRepository, never()).save(any(Qr.class));
    }

    @Test
    void testReturningPageWithQrs() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Qr> qrPage = new PageImpl<>(List.of(qr), pageable, 1);

        QrStatusResponse response = new QrStatusResponse(1L, uuid, 1L, qr.getCreatedAt(), null);

        Page<QrStatusResponse> responsePage = new PageImpl<>(List.of(response), pageable, 1);

        when(qrRepository.findAll(pageable)).thenReturn(qrPage);
        when(qrMapper.toStatusResponsePage(qrPage)).thenReturn(responsePage);

        Page<QrStatusResponse> result = qrService.findAll(pageable);

        assertThat(result.getContent()).containsExactly(response);
        assertThat(result.getTotalElements()).isEqualTo(1);

        verify(qrRepository).findAll(pageable);
        verify(qrMapper).toStatusResponsePage(qrPage);
    }

    @Test
    void testFindByIdIfQrPresent() {
        when(qrRepository.findById(1L)).thenReturn(Optional.of(qr));

        QrStatusResponse response = new QrStatusResponse(1L, uuid, 1L, qr.getCreatedAt(), null);

        when(qrMapper.toStatusResponse(qr)).thenReturn(response);

        QrStatusResponse result = qrService.findById(1L);

        assertThat(result).isEqualTo(response);

        verify(qrRepository).findById(1L);
        verify(qrMapper).toStatusResponse(qr);
    }

    @Test
    void testFindByIdIfQrIsNotPresent() {
        when(qrRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> qrService.findById(1L))
                .isInstanceOf(QrException.class)
                .hasMessage("QR-код не найден. Проход воспрещен")
                .extracting("status")
                .isEqualTo(HttpStatus.NOT_FOUND);

        verify(qrMapper, never()).toStatusResponse(any());
    }

    @Test
    void testUpdatingQr() {
        QrUpdateRequest request = new QrUpdateRequest(1L);

        when(qrRepository.findById(1L)).thenReturn(Optional.of(qr));
        when(qrRepository.save(any(Qr.class))).thenAnswer(invocation -> invocation.getArgument(0));

        QrStatusResponse response = new QrStatusResponse(2L, UUID.randomUUID(), 1L, LocalDateTime.now(), null);

        when(qrMapper.toStatusResponse(any(Qr.class))).thenReturn(response);

        QrStatusResponse result = qrService.updateQr(request);

        assertThat(qr.getUsedAt()).isNotNull();
        assertThat(result).isEqualTo(response);

        verify(qrRepository).findById(1L);
        verify(qrRepository).flush();
        verify(qrRepository).save(argThat(savedQr -> !savedQr.getUuid().equals(uuid) && savedQr.getPerson().equals(person)));
        verify(qrMapper).toStatusResponse(any(Qr.class));
    }

    @Test
    void testUpdatingQrIfQrIsNotPresent() {
        QrUpdateRequest request = new QrUpdateRequest(1L);

        when(qrRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> qrService.updateQr(request))
                .isInstanceOf(QrException.class)
                .hasMessage("QR-код не найден. Проход воспрещен")
                .extracting("status")
                .isEqualTo(HttpStatus.NOT_FOUND);

        verify(qrRepository, never()).save(any(Qr.class));
    }

    @Test
    void testUpdatingQrIfQrIsAlreadyUsed() {
        QrUpdateRequest request = new QrUpdateRequest(1L);
        qr.usedFlag(LocalDateTime.now());

        when(qrRepository.findById(1L)).thenReturn(Optional.of(qr));

        assertThatThrownBy(() -> qrService.updateQr(request))
                .isInstanceOf(QrException.class)
                .hasMessage("QR-код не найден. Проход воспрещен")
                .extracting("status")
                .isEqualTo(HttpStatus.NOT_FOUND);

        verify(qrRepository, never()).save(any(Qr.class));
    }

    @Test
    void testDeleteQr() {
        when(qrRepository.findById(1L)).thenReturn(Optional.of(qr));

        qrService.deleteQr(1L);

        verify(qrRepository).findById(1L);
        verify(qrRepository).delete(qr);
    }

    @Test
    void testDeleteQrIfQrIsNotPresent() {
        when(qrRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> qrService.deleteQr(1L))
                .isInstanceOf(QrException.class)
                .hasMessage("QR-код не найден. Проход воспрещен")
                .extracting("status")
                .isEqualTo(HttpStatus.NOT_FOUND);

        verify(qrRepository, never()).delete(any(Qr.class));
    }
}