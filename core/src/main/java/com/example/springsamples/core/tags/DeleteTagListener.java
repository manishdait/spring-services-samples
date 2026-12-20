package com.example.springsamples.core.tags;

import com.openelements.spring.base.services.tag.PreTagDeleteEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class DeleteTagListener {
  private static final Logger log = LoggerFactory.getLogger(DeleteTagListener.class);

  @EventListener
  public void onTagDelete(PreTagDeleteEvent event) {
    // TODO: Can delete book with that tag.
    log.info("Tag is going to be deleted: {}", event.getTag());
  }
}
