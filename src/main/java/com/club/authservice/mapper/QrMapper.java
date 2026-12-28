package com.club.authservice.mapper;

import com.club.authservice.dto.QrResponse;
import com.club.authservice.dto.QrStatusResponse;
import com.club.authservice.entity.Qr;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
public class QrMapper {
    public QrStatusResponse toStatusResponse(Qr qr) {
        return new QrStatusResponse(qr.getId(), qr.getUuid(), qr.getPerson().getId(), qr.getCreatedAt(), qr.getUsedAt());
    }

    public QrResponse toResponse(Qr qr) {
        return new QrResponse(qr.getPerson().getName(), qr.getUuid());
    }

    public Page<QrStatusResponse> toStatusResponsePage(Page<Qr> qrs) {
        return qrs.map(this::toStatusResponse);
    }
}
