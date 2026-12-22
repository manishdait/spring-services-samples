package com.example.springsamples.core.bookcover;

import com.example.springsamples.core.book.BookEntity;
import com.openelements.spring.base.data.AbstractEntity;
import com.openelements.spring.base.data.image.ImageData;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "bookcover")
public class BookCoverEntity extends AbstractEntity {
  @OneToOne
  @JoinColumn(name = "book_id")
  private BookEntity book;

  @Column(name = "cover", length = ImageData.MAX_IMAGE_SIZE)
  private byte[] cover;

  private String contentType;

  public ImageData toImageData() {
    return ImageData.of(cover, contentType);
  }

  public static BookCoverEntity from(ImageData image) {
    var cover = new BookCoverEntity();
    cover.cover = image.data();
    cover.contentType = image.contentType();
    return cover;
  }

  public BookEntity getBook() {
    return book;
  }

  public void setBook(BookEntity book) {
    this.book = book;
  }

  public byte[] getCover() {
    return cover;
  }

  public void setCover(byte[] cover) {
    this.cover = cover;
  }

  public String getContentType() {
    return contentType;
  }

  public void setContentType(String contentType) {
    this.contentType = contentType;
  }
}
