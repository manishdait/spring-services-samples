package com.example.springsamples.core.book;

import com.openelements.spring.base.data.AbstractEntity;
import com.openelements.spring.base.services.tag.TagEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Database entity that extends {@link AbstractEntity} from the spring-services-core data module */
@Entity
@Table(name = "books")
public class BookEntity extends AbstractEntity {
  @Column(name = "title", nullable = false)
  private String title;

  @Column(name = "author", nullable = false)
  private String author;

  @Column(name = "isbn", nullable = false)
  private String isbn;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "tag_id", nullable = false)
  private TagEntity tag;

  public BookEntity() {}

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getAuthor() {
    return author;
  }

  public void setAuthor(String author) {
    this.author = author;
  }

  public String getIsbn() {
    return isbn;
  }

  public void setIsbn(String isbn) {
    this.isbn = isbn;
  }

  public TagEntity getTag() {
    return tag;
  }

  public void setTag(TagEntity tag) {
    this.tag = tag;
  }
}
