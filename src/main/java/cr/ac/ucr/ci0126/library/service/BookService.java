package cr.ac.ucr.ci0126.library.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import cr.ac.ucr.ci0126.library.dto.CreateBookRequest;
import cr.ac.ucr.ci0126.library.exception.BadRequestException;
import cr.ac.ucr.ci0126.library.exception.ConflictException;
import cr.ac.ucr.ci0126.library.exception.NotFoundException;
import cr.ac.ucr.ci0126.library.model.Book;
import cr.ac.ucr.ci0126.library.repository.BookRepository;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Transactional
    public Book createBook(CreateBookRequest request) {
        String title = cleanRequired(request.title(), "title");
        String author = cleanRequired(request.author(), "author");
        String isbn = cleanRequired(request.isbn(), "isbn");

        if (bookRepository.existsByIsbnIgnoreCase(isbn)) {
            throw new ConflictException("A book with ISBN " + isbn + " already exists");
        }

        return bookRepository.save(new Book(title, author, isbn));
    }

    @Transactional(readOnly = true)
    public List<Book> listBooks() {
        return bookRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Book getBook(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Book " + id + " was not found"));
    }

    private String cleanRequired(String value, String fieldName) {
        if (!StringUtils.hasText(value)) {
            throw new BadRequestException(fieldName + " is required");
        }
        return value.trim();
    }
}
