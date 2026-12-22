package com.example.springsamples.core.bookcover;

import com.example.springsamples.core.book.BookRepository;
import com.openelements.spring.base.data.image.ImageData;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.io.IOException;
import java.util.UUID;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/books")
@Tag(
    name = "BookCover REST API (JWT Authentication)",
    description =
        "Sample REST endpoints for managing book cover. All endpoints are secured using JWT-based authentication.")
@SecurityRequirement(name = "JWT Authentication")
public class BookCoverApiController {
  private final BookCoverRepository bookCoverRepository;
  private final BookRepository bookRepository;

  public BookCoverApiController(
      @NonNull BookCoverRepository bookCoverRepository, @NonNull BookRepository bookRepository) {
    this.bookCoverRepository = bookCoverRepository;
    this.bookRepository = bookRepository;
  }

  @PostMapping(value = "/{bookId}/covers", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<BookCoverDto> uploadCover(
      @RequestParam("file") MultipartFile file, @PathVariable UUID bookId) {
    try {
      var book = bookRepository.findByIdOrThrow(bookId);

      var image = ImageData.of(file).asJpeg(1024, 1024);
      var cover = BookCoverEntity.from(image);
      cover.setBook(book);

      var bookCover = bookCoverRepository.saveAndFlush(cover);
      return ResponseEntity.status(HttpStatus.CREATED)
          .body(new BookCoverDto(book.id(), bookCover.id()));
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  @GetMapping("/covers/{id}")
  public ResponseEntity<byte[]> getCover(@PathVariable UUID id) {
    var cover = bookCoverRepository.findByIdOrThrow(id);
    return cover.toImageData().toHttpResponse();
  }
}
