
// Static Rule

package com.hnp.springruleengine.rules;

import com.hnp.springruleengine.entity.Person;
import org.springframework.stereotype.Component;

@Component
public class PersonAgeValidationRule implements Rule<Person> {

    @Override
    public void apply(Person person) {
        if (person.getAge() < 0) {
            throw new IllegalArgumentException("Age cannot be negative!");
        }
    }
}
