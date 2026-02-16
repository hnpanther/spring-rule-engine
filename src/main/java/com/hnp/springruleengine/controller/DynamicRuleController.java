package com.hnp.springruleengine.controller;


import com.hnp.springruleengine.dto.DynamicRuleRequest;
import com.hnp.springruleengine.entity.Person;
import com.hnp.springruleengine.repository.PersonRepository;
import com.hnp.springruleengine.rules.Rule;
import com.hnp.springruleengine.rules.RuleEngine;
import com.hnp.springruleengine.rules.RuleEvent;
import groovy.lang.GroovyShell;
import lombok.RequiredArgsConstructor;
import org.springframework.data.repository.core.support.RepositoryMethodInvocationListener;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/rules")
@RequiredArgsConstructor
public class DynamicRuleController {

    private final RuleEngine ruleEngine;
    private final PersonRepository personRepository;

//        {
//        "event": "BEFORE_SAVE",
//        "expression": "age <= 100",
//         "entityClass": "com.hnp.springruleengine.entity.Person"
//    }
    @PostMapping("/add-spel")
    public String addDynamicRuleSpEL(@RequestBody DynamicRuleRequest request) throws ClassNotFoundException {

        RuleEvent ruleEvent = RuleEvent.valueOf(request.getEvent().toUpperCase());
        Class<?> clazz = Class.forName(request.getEntityClass());

        String expressionStr = request.getExpression();
        ExpressionParser parser = new SpelExpressionParser();

        Rule<Object> dynamicRule = entity -> {
            StandardEvaluationContext context = new StandardEvaluationContext(entity);
            Boolean result = parser.parseExpression(expressionStr).getValue(context, Boolean.class);
            if (result == null || !result) {
                throw new IllegalArgumentException("Rule validation failed: " + expressionStr);
            }
        };

        ruleEngine.addRule(ruleEvent, clazz, dynamicRule);

        return "Dynamic rule added for event " + ruleEvent + " on " + clazz.getSimpleName();
    }



    /*
{
  "event": "AFTER_SAVE",
  "entityClass": "com.hnp.springruleengine.entity.Person",
  "expression": "if(entity.getName() == 'robert') { def maxAge = repository.findAll().collect{ it.getAge() }.max() ?: 0; def john = new com.hnp.springruleengine.entity.Person(); john.setName('nani'); john.setAge(maxAge + 1); repository.save(john); }"
}

 */

    @PostMapping("/add-groovy")
    public String addDynamicRuleGroovy(@RequestBody DynamicRuleRequest request) throws ClassNotFoundException {

        RuleEvent ruleEvent = RuleEvent.valueOf(request.getEvent().toUpperCase());
        String expression = request.getExpression();
        Class<?> clazz = Class.forName(request.getEntityClass());

        Rule<Object> dynamicRule = entity -> {
            try {
                GroovyShell shell = new GroovyShell();

                shell.setVariable("entity", entity);
                shell.setVariable("repository", personRepository);


                /*
                better way:

                Map<Class<?>, Map<String, Object>> entityContexts = new HashMap<>();

                entityContexts.put(Person.class, Map.of("repository", personRepository));
                entityContexts.put(Order.class, Map.of("repository", orderRepository));
                Map<String, Object> contextVars = entityContexts.get(entity.getClass());
                if (contextVars != null) {
                    contextVars.forEach(shell::setVariable);
                }

                 */

                shell.evaluate(expression);

            } catch (Exception e) {
                throw new RuntimeException("Dynamic Groovy rule execution failed", e);
            }
        };

        ruleEngine.addRule(ruleEvent,clazz, dynamicRule);

        return "Dynamic Groovy rule added for event: " + request.getEvent();
    }

}