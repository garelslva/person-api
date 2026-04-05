package com.sccon.challenge.personapi.service;

import com.sccon.challenge.personapi.exception.ConflictException;
import com.sccon.challenge.personapi.exception.NotFoundException;
import com.sccon.challenge.personapi.message.ApiMessage;
import com.sccon.challenge.personapi.model.Person;
import com.sccon.challenge.personapi.repository.PersonRepository;
import com.sccon.challenge.personapi.service.age.PersonAgeCalculator;
import com.sccon.challenge.personapi.service.salary.PersonSalaryCalculator;
import com.sccon.challenge.personapi.service.validation.PersonValidator;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class PersonService {

    private final PersonRepository repository;
    private final PersonValidator validator;
    private final PersonAgeCalculator ageCalculator;
    private final PersonSalaryCalculator salaryCalculator;

    public PersonService(
            PersonRepository repository,
            PersonValidator validator,
            PersonAgeCalculator ageCalculator,
            PersonSalaryCalculator salaryCalculator
    ) {
        this.repository = repository;
        this.validator = validator;
        this.ageCalculator = ageCalculator;
        this.salaryCalculator = salaryCalculator;
    }

    public Person create(Person person) {
        validator.validateForCreate(person);

        Long id = person.id();
        if (id == null) {
            id = repository.findMaxId().orElse(0L) + 1L;
        } else if (repository.existsById(id)) {
            throw new ConflictException(ApiMessage.PERSON_CONFLICT.format(id));
        }

        return repository.save(withId(id, person));
    }

    public Person getById(Long id) {
        return requirePerson(id);
    }

    public List<Person> listAll() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(Person::name, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public void deleteById(Long id) {
        requirePerson(id);
        repository.deleteById(id);
    }

    public Person update(Long id, Person person) {
        requirePerson(id);
        validator.validateForUpdate(person);
        return repository.save(withId(id, person));
    }

    public Person patch(Long id, String field, String value) {
        Person current = requirePerson(id);
        validator.validatePatchCommand(field, value);

        Person patched = applyPatch(current, field, value);
        validator.validateState(patched);

        return repository.save(patched);
    }

    public Long getAgeById(Long id, String output) {
        Person person = requirePerson(id);
        return ageCalculator.calculate(person, output);
    }

    public BigDecimal getSalaryById(Long id, String output) {
        Person person = requirePerson(id);
        return salaryCalculator.calculate(person, output);
    }

    private Person requirePerson(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException(ApiMessage.PERSON_NOT_FOUND.format(id)));
    }

    private Person applyPatch(Person person, String field, String value) {
        return switch (field) {
            case "name" -> new Person(person.id(), value.trim(), person.birthDate(), person.admissionDate());
            case "birthDate" -> new Person(person.id(), person.name(), LocalDate.parse(value), person.admissionDate());
            case "admissionDate" -> new Person(person.id(), person.name(), person.birthDate(), LocalDate.parse(value));
            default -> throw new IllegalArgumentException(ApiMessage.PATCH_FIELD_INVALID.getMessage());
        };
    }

    private Person withId(Long id, Person person) {
        return new Person(id, person.name(), person.birthDate(), person.admissionDate());
    }
}
