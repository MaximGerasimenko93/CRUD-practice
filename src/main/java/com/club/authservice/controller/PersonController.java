package com.club.authservice.controller;

import com.club.authservice.dto.PersonRequest;
import com.club.authservice.dto.PersonResponse;
import com.club.authservice.entity.Person;
import com.club.authservice.service.PersonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/persons")
public class PersonController {

    private final PersonService personService;

    @GetMapping
    public List<PersonResponse> findAll() {
        return personService.findAll().stream()
                .map(person -> new PersonResponse(
                        person.getId(),
                        person.getName(),
                        person.getAge(),
                        person.getSober()
                ))
                .toList();
    }

    @GetMapping(path = "{id}")
    public PersonResponse findById(@PathVariable Long id) {
        Person byId = personService.findById(id);
        String name = byId.getName();
        Integer age = byId.getAge();
        Boolean sober = byId.getSober();
        return new PersonResponse(id, name, age, sober);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PersonResponse create(@Valid @RequestBody PersonRequest request) {
        Person person = personService.createPerson(request.name(), request.age(), request.sober());
        return new PersonResponse(person.getId(), person.getName(), person.getAge(), person.getSober());
    }

    @PutMapping(path = "{id}")
    public PersonResponse update(@PathVariable Long id, @Valid @RequestBody PersonRequest request) {
        Person person = personService.updatePerson(id, request.name(), request.age(), request.sober());
        return new PersonResponse(person.getId(), person.getName(), person.getAge(), person.getSober());
    }

    @DeleteMapping(path = "{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        personService.deletePerson(id);
        return ResponseEntity.noContent().build();
    }
}
