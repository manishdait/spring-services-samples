package com.example.springsamples.mcp;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Mock book service used by the MCP tools in this sample. */
@Service
public class BookService {
  private final List<BookDto> books =
      new ArrayList<>(
          List.of(
              new BookDto("B001", "Pride and Prejudice", "Jane Austen", 1813, "Romance", true),
              new BookDto("B002", "Emma", "Jane Austen", 1815, "Romance", false),
              new BookDto("B003", "Great Expectations", "Charles Dickens", 1861, "Classic", true),
              new BookDto(
                  "B004", "A Tale of Two Cities", "Charles Dickens", 1859, "Historical", true),
              new BookDto(
                  "B005", "Adventures of Huckleberry Finn", "Mark Twain", 1884, "Adventure", true),
              new BookDto("B006", "War and Peace", "Leo Tolstoy", 1869, "Historical", false),
              new BookDto("B007", "Anna Karenina", "Leo Tolstoy", 1878, "Classic", true),
              new BookDto(
                  "B008", "Crime and Punishment", "Fyodor Dostoevsky", 1866, "Psychological", true),
              new BookDto("B009", "Frankenstein", "Mary Shelley", 1818, "Science Fiction", true),
              new BookDto(
                  "B010",
                  "Twenty Thousand Leagues Under the Seas",
                  "Jules Verne",
                  1870,
                  "Science Fiction",
                  false),
              new BookDto(
                  "B011",
                  "Around the World in Eighty Days",
                  "Jules Verne",
                  1872,
                  "Adventure",
                  true),
              new BookDto("B012", "Gitanjali", "Rabindranath Tagore", 1910, "Poetry", true),
              new BookDto("B013", "Moby-Dick", "Herman Melville", 1851, "Adventure", true),
              new BookDto(
                  "B014",
                  "The Hound of the Baskervilles",
                  "Arthur Conan Doyle",
                  1902,
                  "Mystery",
                  false),
              new BookDto(
                  "B015", "A Study in Scarlet", "Arthur Conan Doyle", 1887, "Mystery", true)));

  /** Returns every book in the catalog, borrowed or not. */
  public List<BookDto> findAll() {
    return books;
  }

  /** Returns the books published in the given year. */
  public List<BookDto> findByYear(int year) {
    return books.stream().filter(b -> b.publishedYear() == year).toList();
  }

  /** Finds one book by its id. */
  public Optional<BookDto> findById(String id) {
    return books.stream().filter(b -> b.id().equals(id)).findFirst();
  }
}
