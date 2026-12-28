package com.club.authservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@NoArgsConstructor
@Table(name = "persons")
public class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    private Long id;

    @Getter
    @NotNull
    @Column(nullable = false, unique = true, updatable = false)
    private UUID uuid;

    @Getter
    @Setter
    @NotNull
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String name;

    @Getter
    @Setter
    @NotNull
    @Min(18)
    @Column(nullable = false)
    private Integer age;

    @Getter
    @Setter
    @Column(nullable = false)
    private boolean deleted;

    public Person(String name, Integer age) {
        this.uuid = UUID.randomUUID();
        this.name = name;
        this.age = age;
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Person that)) return false;
        return getUuid() != null && getUuid().equals(that.getUuid());
    }

    @Override
    public final int hashCode() {
        return getUuid() != null ? getUuid().hashCode() : Person.class.hashCode();
    }

    @Override
    public String toString() {
        return "Person{" + "id=" + id + ", uuid=" + uuid + ", name='" + name + '\'' + ", age=" + age + ", deleted=" + deleted + '}';
    }
}