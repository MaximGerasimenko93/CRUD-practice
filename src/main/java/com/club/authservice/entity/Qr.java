package com.club.authservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@NoArgsConstructor
@Table(name = "qrs")
public class Qr {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    private Long id;

    @Getter
    @NotNull
    @Column(nullable = false, unique = true)
    private UUID uuid;

    @ManyToOne
    @JoinColumn(name = "person_id", nullable = false)
    @Getter
    @NotNull
    private Person person;

    @Column(name = "created_at", nullable = false)
    @Getter
    @NotNull
    private LocalDateTime createdAt;

    @Getter
    @Column(name = "used_at")
    private LocalDateTime usedAt;

    public void usedFlag(LocalDateTime usedAt) {
        this.usedAt = usedAt;
    }

    public Qr(UUID uuid, Person person, LocalDateTime createdAt) {
        this.uuid = uuid;
        this.person = person;
        this.createdAt = createdAt;
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Qr that)) return false;

        return getUuid() != null && getUuid().equals(that.getUuid());
    }

    @Override
    public final int hashCode() {
        return Objects.hashCode(getUuid());
    }

    @Override
    public String toString() {
        return "Qr{" + "id=" + id + ", uuid=" + uuid + ", personId=" + person.getId() + ", personName='" + person.getName() + '\'' + ", createdAt=" + createdAt + ", usedAt=" + usedAt + '}';
    }
}