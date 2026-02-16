package com.hnp.springruleengine.rules;

import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class RuleEngine {

    private final Map<RuleEvent, Map<Class<?>, List<Rule<?>>>> rules = new EnumMap<>(RuleEvent.class);

    public RuleEngine() {
        for (RuleEvent event : RuleEvent.values()) {
            rules.put(event, new HashMap<>());
        }
    }

    public void addRule(RuleEvent event, Class<?> entityClass, Rule<?> rule) {
        rules
                .get(event)
                .computeIfAbsent(entityClass, c -> new ArrayList<>())
                .add(rule);
    }

    @SuppressWarnings("unchecked")
    public <T> void execute(RuleEvent event, T entity) {
        Map<Class<?>, List<Rule<?>>> eventRules = rules.get(event);
        if (eventRules == null) return;

        List<Rule<?>> entityRules = eventRules.get(entity.getClass());
        if (entityRules == null) return;

        for (Rule<?> rule : entityRules) {
            ((Rule<T>) rule).apply(entity);
        }
    }
}