package com.club.authservice.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "qrs")
public class Qr {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private UUID uuid;
    @ManyToOne
    @JoinColumn(name = "person_id")
    private Person person;
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @Column(name = "used_at")
    private LocalDateTime usedAt;

    public Qr() {

    }

    public Qr(UUID uuid, Person person, LocalDateTime createdAt, LocalDateTime usedAt) {
        this.uuid = uuid;
        this.person = person;
        this.createdAt = createdAt;
        this.usedAt = usedAt;
    }

    public Long getId() {
        return id;
    }

    public UUID getUuid() {
        return uuid;
    }

    public Person getPerson() {
        return person;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUsedAt() {
        return usedAt;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public void setPerson(Person person) {
        this.person = person;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUsedAt(LocalDateTime usedAt) {
        this.usedAt = usedAt;
    }
}
