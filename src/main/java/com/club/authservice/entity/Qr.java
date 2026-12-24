package com.club.authservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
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
        if (!(o instanceof Qr that)) return false;
        return getId() != null && getId().equals(that.getId());
    }

    @Override
    public final int hashCode() {
        return Qr.class.hashCode();
    }

    @Override
    public String toString() {
        return "qr{id = " + id + " person_id = " + person.getId() + " person_name = " + person.getName() + " created_at = " + createdAt + " used_at = " + usedAt + "}";
    }
}