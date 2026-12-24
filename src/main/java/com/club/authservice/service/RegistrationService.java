package com.club.authservice.service;

import com.club.authservice.entity.Person;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final PersonService personService;
    private final QrService qrService;

    @Transactional
    public Person registerPerson(String name, Integer age, Boolean sober) {
        Person person = personService.createPerson(name, age, sober);
        qrService.createInitialQr(person);
        return person;
    }
}
