package com.club.authservice.repository;

import com.club.authservice.entity.Person;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PersonRepository extends JpaRepository<Person, Long> {

    Page<Person> findByDeletedIsFalse(Pageable pageable);

    Optional<Person> findByIdAndDeletedIsFalse(Long id);
}