CREATE TABLE books (
    id UUID NOT NULL PRIMARY KEY,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    isbn VARCHAR(13) NOT NULL
);

CREATE TABLE book_keywords (
    book_id UUID NOT NULL REFERENCES books (id),
    keyword VARCHAR(255) NOT NULL
);
