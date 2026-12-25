package com.example.books.service;

import com.example.books.model.Book;
import com.example.books.repository.BookRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BookServiceImpl implements BookService {
    private final BookRepository repository;

    public BookServiceImpl(BookRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Book> getAllBooks() {
        return repository.findAll();
    }

    @Override
    public Book addBook(Book book) {
        if (book.title() == null || book.title().isBlank()) {
            throw new IllegalArgumentException("Title is required.");
        }
        if (book.author() == null || book.author().isBlank()) {
            throw new IllegalArgumentException("Author is required.");
        }
        return repository.save(book);
    }

    @Override
    public void deleteBook(long id) {
        if (!repository.deleteById(id)) {
            throw new BookNotFoundException(id);
        }
    }
}
