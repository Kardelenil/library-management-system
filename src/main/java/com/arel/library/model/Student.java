package com.arel.library.model;

import com.arel.library.strategy.StudentBorrowingStrategy;

public final class Student extends Patron {
    public Student(String id, String name) {
        super(id, name, new StudentBorrowingStrategy());
    }
}
