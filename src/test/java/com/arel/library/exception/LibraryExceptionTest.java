package com.arel.library.exception;

import com.arel.library.model.Book;
import com.arel.library.service.Library;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LibraryExceptionTest {


    @Test
    void domainExceptionsCanBeCaughtThroughSharedUncheckedBase() {
        // Arrange
        Library library = new Library();
        library.addItem(new Book("B1", "Java"));

        // Act
        LibraryException failure = assertThrows(LibraryException.class,
                () -> library.addItem(new Book("B1", "Duplicate")));

        // Assert
        assertInstanceOf(DuplicateItemException.class, failure);
        assertTrue(failure.getMessage().contains("B1"));
    }
}
