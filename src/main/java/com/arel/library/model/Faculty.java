package com.arel.library.model;

import com.arel.library.strategy.FacultyBorrowingStrategy;

public final class Faculty extends Patron {
    public Faculty(String id, String name) {
        super(id, name, new FacultyBorrowingStrategy());
    }
}
