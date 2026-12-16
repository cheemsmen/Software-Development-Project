package edu.course.demo.library.store;

import java.util.LinkedHashMap;
import java.util.Map;
import edu.course.demo.library.state.Book;

public class BookStore {
    private final Map<String, Book> books = new LinkedHashMap<>();

    public void add(Book book) {
        books.put(book.id(), book);
    }

    public Book find(String bookId) {
        return books.get(bookId);
    }

    public Book require(String bookId) {
        Book book = books.get(bookId);
        if (book == null) {
            throw new IllegalArgumentException("图书不存在:" + bookId);
        }
        return book;
    }

    public int count() {
        return books.size();
    }
}
