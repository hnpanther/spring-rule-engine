package com.hnp.springruleengine.rules;

// functional interface
public interface Rule<T> {
    void apply(T entity);
}
