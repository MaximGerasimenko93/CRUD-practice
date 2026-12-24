package com.club.authservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@NoArgsConstructor
@Table(name = "persons")
public class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    private Long id;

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
    @NotNull
    @Column(nullable = false)
    private Boolean sober;

    @Getter
    @Setter
    @NotNull
    @Column(nullable = false)
    private Boolean deleted = false;

    public Person(String name, Integer age, Boolean sober) {
        this.name = name;
        this.age = age;
        this.sober = sober;
    }

    @Override
    public final boolean equals(Object o) {
        if (!(o instanceof Person that)) return false;
        return getId() != null && getId().equals(that.getId());
    }


    @Override
    public final int hashCode() {
        return Person.class.hashCode();
    }

    @Override
    public String toString() {
        return "guest{id = " + id + " person_name = " + name + " age = " + age + " is_sober = " + sober + "}";
    }
}