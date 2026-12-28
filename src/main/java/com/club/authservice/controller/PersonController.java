package com.club.authservice.controller;

import com.club.authservice.dto.PersonRequest;
import com.club.authservice.dto.PersonResponse;
import com.club.authservice.entity.Person;
import com.club.authservice.mapper.PersonMapper;
import com.club.authservice.service.PersonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/persons")
public class PersonController {

    private final PersonService personService;
    private final PersonMapper personMapper;

    @GetMapping
    public Page<PersonResponse> findAll(Pageable pageable) {
        Page<Person> allPersons = personService.findAll(pageable);
        return personMapper.toResponsePage(allPersons);
    }

    @GetMapping(path = "{id}")
    public PersonResponse findById(@PathVariable Long id) {
        Person byId = personService.findById(id);
        return personMapper.toResponse(byId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PersonResponse create(@Valid @RequestBody PersonRequest request) {
        Person person = personService.createPerson(request.name(), request.age());
        return personMapper.toResponse(person);
    }

    @PutMapping(path = "{id}")
    public PersonResponse update(@PathVariable Long id, @Valid @RequestBody PersonRequest request) {
        Person updatedPerson = personService.updatePerson(
                id,
                request.name(),
                request.age()
        );
        return personMapper.toResponse(updatedPerson);
    }

    @DeleteMapping(path = "{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        personService.deletePerson(id);
        return ResponseEntity.noContent().build();
    }
}