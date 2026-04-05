package com.sccon.challenge.personapi.repository;

import com.sccon.challenge.personapi.model.Person;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class PersonRepositoryTest {

    private PersonRepository repository;

    @BeforeEach
    void setUp() {
        repository = new PersonRepository();
        repository.init(); // manually invoke @PostConstruct for unit test
    }

    @Test
    void shouldHaveThreeSeedPersonsAfterInit() {
        List<Person> all = repository.findAll();
        assertEquals(3, all.size());
    }

    @Test
    void shouldFindSeedPersonById() {
        Optional<Person> person = repository.findById(1L);
        assertTrue(person.isPresent());
        assertEquals("Ana Costa", person.get().name());
    }

    @Test
    void shouldSaveAndRetrieve() {
        Person person = new Person(10L, "Test", LocalDate.of(2000, 1, 1), LocalDate.of(2020, 1, 1));
        repository.save(person);

        Optional<Person> found = repository.findById(10L);
        assertTrue(found.isPresent());
        assertEquals("Test", found.get().name());
    }

    @Test
    void shouldDeleteById() {
        repository.deleteById(1L);
        assertTrue(repository.findById(1L).isEmpty());
    }

    @Test
    void shouldReturnEmptyForNonExistentId() {
        assertTrue(repository.findById(99L).isEmpty());
    }

    @Test
    void shouldCheckExistence() {
        assertTrue(repository.existsById(1L));
        assertFalse(repository.existsById(99L));
    }

    @Test
    void shouldFindMaxId() {
        assertEquals(3L, repository.findMaxId().orElse(0L));
    }

    @Test
    void shouldFindMaxIdAfterAddingHigherId() {
        repository.save(new Person(50L, "X", LocalDate.of(2000, 1, 1), LocalDate.of(2020, 1, 1)));
        assertEquals(50L, repository.findMaxId().orElse(0L));
    }
}
