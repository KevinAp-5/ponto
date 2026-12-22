package com.glad.api.posts.internal.domain;

import java.util.List;

import com.glad.api.employees.internal.domain.Employee;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;


@Entity
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false, unique = true)
    private Long id;


    @Column(updatable = true)
    private String name;

    @OneToMany(fetch = FetchType.LAZY)
    private List<Employee> employees;

}
