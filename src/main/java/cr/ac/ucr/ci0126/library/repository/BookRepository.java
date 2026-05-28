package cr.ac.ucr.ci0126.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import cr.ac.ucr.ci0126.library.model.Book;

public interface BookRepository extends JpaRepository<Book, Long> {

    boolean existsByIsbnIgnoreCase(String isbn);
}
