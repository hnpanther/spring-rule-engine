package com.hnp.springruleengine.service;

import com.hnp.springruleengine.entity.Person;
import com.hnp.springruleengine.repository.PersonRepository;
import com.hnp.springruleengine.rules.RuleEngine;
import com.hnp.springruleengine.rules.RuleEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PersonService {

    private final PersonRepository personRepository;
    private final RuleEngine ruleEngine;

    public Person savePerson(Person person) {
        ruleEngine.execute(RuleEvent.BEFORE_SAVE, person);
        Person saved = personRepository.save(person);
        ruleEngine.execute(RuleEvent.AFTER_SAVE, saved);
        return saved;
    }

    public Person updatePerson(Person person) {
        ruleEngine.execute(RuleEvent.BEFORE_UPDATE, person);
        Person updated = personRepository.save(person);
        ruleEngine.execute(RuleEvent.AFTER_UPDATE, updated);
        return updated;
    }

    public void deletePerson(Person person) {
        ruleEngine.execute(RuleEvent.BEFORE_DELETE, person);
        personRepository.delete(person);
        ruleEngine.execute(RuleEvent.AFTER_DELETE, person);
    }

    public List<Person> getAllPersons() {
        return personRepository.findAll();
    }

    public Person getPersonById(Long id) {
        return personRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Person not found"));
    }
}
