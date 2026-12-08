package be.sos.service;

import be.sos.model.Course;
import be.sos.model.Person;
import be.sos.model.Sandwich;
import be.sos.record.SandwichRecord;
import be.sos.repository.PersonFileRepository;
import be.sos.repository.PersonRepository;
import be.sos.utils.PasswordUtils;

import java.util.List;
import java.util.Optional;

public class PersonService {

    private final PersonRepository personRepository;

    public PersonService(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    public Optional<Person> validateCredentials(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return Optional.empty();
        }

        String normalizedEmail = username.trim();
        return personRepository.findAll()
                .stream()
                .filter(p -> p.getEmail() != null && p.getEmail().equalsIgnoreCase(normalizedEmail))
                .filter(p -> PasswordUtils.checkPassword(password, p.getHashedPassword()))
                .findFirst();
    }

    public Optional<Person> getPersonById(Integer id) {
        return personRepository.findById(id);
    }

    public List<Person> getPersonByIds(List<Integer> ids) {
        return personRepository.findByIds(ids);
    }

    public Person addPersonWithId(Person newPerson) {
        return personRepository.addWithId(newPerson);
    }

    public void clearAllPersons() {
        personRepository.clearAll();
    }

    public String getHeaderFile() {
        return personRepository.getHeaderFile();
    }
}
