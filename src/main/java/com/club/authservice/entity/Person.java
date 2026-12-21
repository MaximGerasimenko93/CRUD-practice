package com.club.authservice.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "persons")
public class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private int age;
    private boolean sober;

    public Person() {

    }

    public Person(String name, int age, boolean sober) {
        this.name = name;
        this.age = age;
        this.sober = sober;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public boolean isSober() {
        return sober;
    }

    public void setSober(boolean sober) {
        this.sober = sober;
    }
}
