package com.hnp.springruleengine.dto;

import lombok.Data;

@Data
public class DynamicRuleRequest {
    private String event;        // for example BEFORE_UPDATE
    private String expression;   // for example "age >= 0"
    private String entityClass;  // full qualified class name for example com.hnp.springruleengine.entity.Person
}