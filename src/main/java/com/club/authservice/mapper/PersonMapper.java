package com.club.authservice.mapper;

import com.club.authservice.dto.PersonResponse;
import com.club.authservice.entity.Person;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
public class PersonMapper {

    public PersonResponse toResponse(Person person) {
        return new PersonResponse(person.getId(), person.getName(), person.getAge());
    }

    public Page<PersonResponse> toResponsePage(Page<Person> persons) {
        return persons.map(this::toResponse);
    }
}
