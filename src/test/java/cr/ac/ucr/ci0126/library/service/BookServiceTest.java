package cr.ac.ucr.ci0126.library.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cr.ac.ucr.ci0126.library.dto.CreateBookRequest;
import cr.ac.ucr.ci0126.library.exception.BadRequestException;
import cr.ac.ucr.ci0126.library.exception.ConflictException;
import cr.ac.ucr.ci0126.library.exception.NotFoundException;
import cr.ac.ucr.ci0126.library.model.Book;
import cr.ac.ucr.ci0126.library.model.BookStatus;
import cr.ac.ucr.ci0126.library.repository.BookRepository;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void createBook_withValidData_savesBookAsAvailable() {
        CreateBookRequest request = new CreateBookRequest(" Clean Code ", " Robert C. Martin ", " 9780132350884 ");
        when(bookRepository.existsByIsbnIgnoreCase("9780132350884")).thenReturn(false);
        when(bookRepository.save(org.mockito.ArgumentMatchers.any(Book.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Book created = bookService.createBook(request);

        assertThat(created.getTitle()).isEqualTo("Clean Code");
        assertThat(created.getAuthor()).isEqualTo("Robert C. Martin");
        assertThat(created.getIsbn()).isEqualTo("9780132350884");
        assertThat(created.getStatus()).isEqualTo(BookStatus.AVAILABLE);
        verify(bookRepository).save(org.mockito.ArgumentMatchers.any(Book.class));
    }

    @Test
    void createBook_withDuplicateIsbn_throwsConflict() {
        CreateBookRequest request = new CreateBookRequest("Clean Code", "Robert C. Martin", "9780132350884");
        when(bookRepository.existsByIsbnIgnoreCase("9780132350884")).thenReturn(true);

        assertThatThrownBy(() -> bookService.createBook(request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void createBook_withBlankTitle_throwsBadRequest() {
        CreateBookRequest request = new CreateBookRequest(" ", "Robert C. Martin", "9780132350884");

        assertThatThrownBy(() -> bookService.createBook(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("title is required");

        verifyNoMoreInteractions(bookRepository);
    }

    @Test
    void getBook_whenBookExists_returnsBook() {
        Book book = new Book("Clean Code", "Robert C. Martin", "9780132350884");
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        Book found = bookService.getBook(1L);

        assertThat(found).isSameAs(book);
    }

    @Test
    void getBook_whenBookDoesNotExist_throwsNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.getBook(99L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Book 99");
    }
}
