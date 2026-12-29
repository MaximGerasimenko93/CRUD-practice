package com.club.authservice.service;

import com.club.authservice.dto.PersonRequest;
import com.club.authservice.dto.PersonResponse;
import com.club.authservice.dto.PersonUpdateRequest;
import com.club.authservice.entity.Person;
import com.club.authservice.exception.PersonException;
import com.club.authservice.mapper.PersonMapper;
import com.club.authservice.repository.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PersonServiceTest {

    @Mock
    private PersonRepository personRepository;

    @Mock
    private PersonMapper personMapper;

    @InjectMocks
    private PersonService personService;

    private Person person;
    private PersonResponse personResponse;

    @BeforeEach
    void setUpPerson() {
        person = new Person("Иван Иванов", 30);
        personResponse = new PersonResponse(1L, "Иван Иванов", 30);
    }

    @Test
    void testFindByIdIfPersonPresent() {
        when(personRepository.findByIdAndDeletedIsFalse(1L)).thenReturn(Optional.of(person));
        when(personMapper.toResponse(person)).thenReturn(personResponse);

        PersonResponse result = personService.findById(1L);

        assertThat(result).isEqualTo(personResponse);
        verify(personRepository).findByIdAndDeletedIsFalse(1L);
        verify(personMapper).toResponse(person);
    }

    @Test
    void testFindIdIfPersonIsNotPresent() {
        when(personRepository.findByIdAndDeletedIsFalse(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> personService.findById(1L))
                .isInstanceOf(PersonException.class)
                .hasMessage("Гость не найден. Проход воспрещен")
                .extracting("status")
                .isEqualTo(HttpStatus.NOT_FOUND);

        verify(personMapper, never()).toResponse(any());
    }

    @Test
    void testReturningPageWithPersons() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Person> personPage = new PageImpl<>(List.of(person), pageable, 1);
        Page<PersonResponse> responsePage = new PageImpl<>(List.of(personResponse), pageable, 1);

        when(personRepository.findByDeletedIsFalse(pageable)).thenReturn(personPage);
        when(personMapper.toResponsePage(personPage)).thenReturn(responsePage);

        Page<PersonResponse> result = personService.findAll(pageable);

        assertThat(result.getContent()).containsExactly(personResponse);
        assertThat(result.getTotalElements()).isEqualTo(1);

        verify(personRepository).findByDeletedIsFalse(pageable);
        verify(personMapper).toResponsePage(personPage);
    }

    @Test
    void testReturningResponsePerson() {
        PersonRequest request = new PersonRequest("Иван Иванов", 30);

        when(personRepository.save(any(Person.class))).thenReturn(person);
        when(personMapper.toResponse(person)).thenReturn(personResponse);

        PersonResponse result = personService.createPerson(request);

        assertThat(result).isEqualTo(personResponse);

        verify(personRepository).save(argThat(savedPerson -> savedPerson.getName().equals("Иван Иванов")
                        && savedPerson.getAge().equals(30)));
        verify(personMapper).toResponse(person);
    }

    @Test
    void testUpdatingPerson() {
        PersonUpdateRequest request = new PersonUpdateRequest(1L, "Пётр Петров", 35);
        PersonResponse updatedResponse = new PersonResponse(1L, "Пётр Петров", 35);

        when(personRepository.findByIdAndDeletedIsFalse(1L)).thenReturn(Optional.of(person));
        when(personMapper.toResponse(person)).thenReturn(updatedResponse);

        PersonResponse result = personService.updatePerson(request);

        assertThat(person.getName()).isEqualTo("Пётр Петров");
        assertThat(person.getAge()).isEqualTo(35);
        assertThat(result).isEqualTo(updatedResponse);

        verify(personRepository).findByIdAndDeletedIsFalse(1L);
        verify(personMapper).toResponse(person);
        verify(personRepository, never()).save(any(Person.class));
    }

    @Test
    void testThrowExceptionIfPersonExist() {
        PersonUpdateRequest request = new PersonUpdateRequest(1L, "Пётр Петров", 35);

        when(personRepository.findByIdAndDeletedIsFalse(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> personService.updatePerson(request))
                .isInstanceOf(PersonException.class)
                .hasMessage("Гость не найден. Проход воспрещен")
                .extracting("status")
                .isEqualTo(HttpStatus.NOT_FOUND);

        verify(personMapper, never()).toResponse(any());
    }

    @Test
    void testDeletePerson() {
        when(personRepository.findByIdAndDeletedIsFalse(1L)).thenReturn(Optional.of(person));

        personService.deletePerson(1L);

        assertThat(person.isDeleted()).isTrue();

        verify(personRepository).findByIdAndDeletedIsFalse(1L);
        verify(personRepository, never()).delete(any(Person.class));
    }

    @Test
    void testDeletePersonIfHeIsNotPresented() {
        when(personRepository.findByIdAndDeletedIsFalse(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> personService.deletePerson(1L))
                .isInstanceOf(PersonException.class)
                .hasMessage("Гость не найден. Проход воспрещен")
                .extracting("status")
                .isEqualTo(HttpStatus.NOT_FOUND);

        verify(personRepository, never()).delete(any(Person.class));
    }
}