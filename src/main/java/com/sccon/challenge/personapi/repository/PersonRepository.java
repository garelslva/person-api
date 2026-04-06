package com.sccon.challenge.personapi.repository;

import com.sccon.challenge.personapi.model.Person;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class PersonRepository {

    private final ConcurrentHashMap<Long, Person> storage = new ConcurrentHashMap<>();

    @PostConstruct
    void init() {
        save(new Person(1L, "Ana Costa", LocalDate.of(1995, 3, 15), LocalDate.of(2020, 6, 1)));
        save(new Person(2L, "Bruno Lima", LocalDate.of(2000, 8, 22), LocalDate.of(2022, 1, 10)));
        save(new Person(3L, "Carla Souza", LocalDate.of(1988, 12, 1), LocalDate.of(2019, 3, 20)));
    }

    public Person save(Person person) {
        Objects.requireNonNull(person, "person não deve esta null");
        Long id = Objects.requireNonNull(person.id(), "person id não deve esta null");
        storage.put(id, person);
        return person;
    }

    public Optional<Person> findById(Long id) {
        return Optional.ofNullable(storage.get(Objects.requireNonNull(id, "id não deve esta null")));
    }

    public List<Person> findAll() {
        return List.copyOf(storage.values());
    }

    public void deleteById(Long id) {
        storage.remove(Objects.requireNonNull(id, "id não deve esta null"));
    }

    public boolean existsById(Long id) {
        return storage.containsKey(Objects.requireNonNull(id, "id não deve esta null"));
    }

    public Optional<Long> findMaxId() {
        return storage.keySet().stream().max(Long::compareTo);
    }
}
