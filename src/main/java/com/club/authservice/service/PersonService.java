package com.club.authservice.service;

import com.club.authservice.dto.PersonRequest;
import com.club.authservice.dto.PersonResponse;
import com.club.authservice.dto.PersonUpdateRequest;
import com.club.authservice.entity.Person;
import com.club.authservice.exception.PersonException;
import com.club.authservice.mapper.PersonMapper;
import com.club.authservice.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PersonService {

    private final PersonRepository personRepository;
    private final PersonMapper personMapper;

    public PersonResponse findById(Long id) {
        Person person = personRepository.findByIdAndDeletedIsFalse(id)
                .orElseThrow(() -> new PersonException("Гость не найден. Проход воспрещен", HttpStatus.NOT_FOUND));
        return personMapper.toResponse(person);
    }

    public Page<PersonResponse> findAll(Pageable pageable) {
        Page<Person> notDeletedPersons = personRepository.findByDeletedIsFalse(pageable);
        return personMapper.toResponsePage(notDeletedPersons);
    }

    @Transactional
    public PersonResponse createPerson(PersonRequest request) {
        Person savedPerson = personRepository.save(new Person(request.name(), request.age()));
        return personMapper.toResponse(savedPerson);
    }

    @Transactional
    public PersonResponse updatePerson(PersonUpdateRequest request) {
        Person person = personRepository.findByIdAndDeletedIsFalse(request.id())
                .orElseThrow(() -> new PersonException("Гость не найден. Проход воспрещен", HttpStatus.NOT_FOUND));
        person.setName(request.name());
        person.setAge(request.age());
        return personMapper.toResponse(person);
    }

    @Transactional
    public void deletePerson(Long id) {
        Person person = personRepository.findByIdAndDeletedIsFalse(id)
                .orElseThrow(() -> new PersonException("Гость не найден. Проход воспрещен", HttpStatus.NOT_FOUND));
        person.setDeleted(true);
    }
}