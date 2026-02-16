package com.hnp.springruleengine.controller;

import com.hnp.springruleengine.entity.Person;
import com.hnp.springruleengine.rules.Rule;
import com.hnp.springruleengine.rules.RuleEngine;
import com.hnp.springruleengine.rules.RuleEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rules")
@RequiredArgsConstructor
public class RuleController {

    private final RuleEngine ruleEngine;

//    add rule with lambda - functional interface
//    POST /api/rules/add-age-rule?event=before_save
    @PostMapping("/add-age-rule")
    public String addAgeRule(@RequestParam String event) {
        RuleEvent ruleEvent = RuleEvent.valueOf(event.toUpperCase());

        Rule<Person> ageRule = person -> {
            if(person.getAge() > 100) {
                throw new IllegalArgumentException("Age cannot greater than 100!");
            }
        };

        ruleEngine.addRule(ruleEvent,Person.class, ageRule);
        return "Rule added for event: " + event;
    }
}
