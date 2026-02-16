package com.hnp.springruleengine.rules;

import com.hnp.springruleengine.entity.Person;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RuleConfig {

    private final RuleEngine ruleEngine;
    private final PersonAgeValidationRule ageRule;

    @PostConstruct
    public void init() {
//        ruleEngine.addRule(RuleEvent.BEFORE_UPDATE, ageRule);
        ruleEngine.addRule(RuleEvent.BEFORE_SAVE, Person.class, ageRule);
    }
}
