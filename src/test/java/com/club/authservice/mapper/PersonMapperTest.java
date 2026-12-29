package com.club.authservice.mapper;

import com.club.authservice.dto.PersonResponse;
import com.club.authservice.entity.Person;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class PersonMapperTest {

    private PersonMapper personMapper;
    private Person person;

    @BeforeEach
    void setUpPerson() {
        personMapper = new PersonMapper();
        person = new Person("Иван Иванов", 30);
    }

    @Test
    void testReturningPersonResponse() {
        PersonResponse result = personMapper.toResponse(person);

        assertThat(result.id()).isNull();
        assertThat(result.name()).isEqualTo(person.getName());
        assertThat(result.age()).isEqualTo(person.getAge());
    }

    @Test
    void testReturningPageWithPersons() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Person> personPage =
                new PageImpl<>(List.of(person), pageable, 1);

        Page<PersonResponse> result =
                personMapper.toResponsePage(personPage);

        assertThat(result.getContent()).containsExactly(
                new PersonResponse(null, "Иван Иванов", 30)
        );
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getNumber()).isZero();
        assertThat(result.getSize()).isEqualTo(10);
    }
}