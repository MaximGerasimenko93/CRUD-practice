package com.club.authservice.service;

import com.club.authservice.entity.Person;
import com.club.authservice.exception.PersonException;
import com.club.authservice.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PersonService {

    private final PersonRepository personRepository;

    public Person findById(Long id) {
        return personRepository.findByIdAndDeletedIsFalse(id)
                .orElseThrow(() -> new PersonException("Гость не найден. Проход воспрещен"));
    }

    public Page<Person> findAll(Pageable pageable) {
        return personRepository.findByDeletedIsFalse(pageable);
    }

    @Transactional
    public Person createPerson(String name, Integer age) {
        return personRepository.save(new Person(name, age));
    }

    @Transactional
    public Person updatePerson(Long id, String name, Integer age) {
        Person person = findById(id);
        person.setName(name);
        person.setAge(age);
        return person;
    }

    @Transactional
    public void deletePerson(Long id) {
        Person person = findById(id);
        person.setDeleted(true);
    }
}