package com.club.authservice.service;

import com.club.authservice.entity.Person;
import com.club.authservice.exception.PersonException;
import com.club.authservice.repository.PersonRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PersonService {

    private final PersonRepository personRepository;

    public Person findById(Long id) {
        Optional<Person> byId = personRepository.findById(id);
        if (byId.isEmpty()) {
            throw new PersonException("Гость не найден. Проход воспрещен");
        }
        return byId.get();
    }

    public List<Person> findAll() {
        return personRepository.findAll().stream()
                .filter(person -> !person.getDeleted())
                .toList();
    }

    @Transactional
    public Person createPerson(String name, Integer age, Boolean sober) {
        return personRepository.save(new Person(name, age, sober));
    }

    @Transactional
    public Person updatePerson(Long id, String name, Integer age, Boolean sober) {
        Person byId = findById(id);
        byId.setName(name);
        byId.setAge(age);
        byId.setSober(sober);
        return byId;
    }

    @Transactional
    public void deletePerson(Long id) {
        Person byId = findById(id);
        if (byId.getDeleted()) {
            throw new PersonException("Гость не найден. Проход воспрещен");
        } else {
            byId.setDeleted(true);
        }
    }
}
