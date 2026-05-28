PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS books (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    author TEXT NOT NULL,
    isbn TEXT NOT NULL,
    status TEXT NOT NULL CHECK (status IN ('AVAILABLE', 'BORROWED')),
    CONSTRAINT uk_books_isbn UNIQUE (isbn)
);

CREATE TABLE IF NOT EXISTS loans (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    book_id INTEGER NOT NULL,
    borrower_name TEXT NOT NULL,
    borrowed_at DATE NOT NULL,
    due_at DATE NOT NULL,
    returned_at DATE,
    late_fee NUMERIC(10, 2) NOT NULL DEFAULT 0,
    CONSTRAINT fk_loans_book FOREIGN KEY (book_id) REFERENCES books(id)
);

CREATE INDEX IF NOT EXISTS idx_loans_book_id ON loans(book_id);
