package com.hnp.springruleengine.repository;

import com.hnp.springruleengine.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonRepository extends JpaRepository<Person, Long> {
}
