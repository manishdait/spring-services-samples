package com.example.springsamples.tenant;

import com.openelements.spring.base.tenant.AbstractMultitenantEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "note")
public class NoteEntity extends AbstractMultitenantEntity {
  @Column(name = "title", nullable = false)
  private String title;

  public String getTitle() {
    return title;
  }

  public void setTitle(final String title) {
    this.title = title;
  }
}
