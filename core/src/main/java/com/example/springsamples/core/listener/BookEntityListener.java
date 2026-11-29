package com.example.springsamples.core.listener;

import com.example.springsamples.core.dao.BookDto;
import com.openelements.spring.base.events.OnObjectCreate;
import com.openelements.spring.base.events.OnObjectDelete;
import com.openelements.spring.base.events.OnObjectUpdate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Event listener that handles lifecycle events for {@link
 * com.example.springsamples.core.entity.BookEntity} entities using the spring-services-core event
 * module.
 *
 * <p>Listens for entity creation, update, and deletion events and logs the corresponding entity
 * identifiers. For update events, it also logs the previous entity state when available.
 */
@Component
public class BookEntityListener {
  private static final Logger log = LoggerFactory.getLogger(BookEntityListener.class);

  /** Handles book creation events. */
  @EventListener
  public void onCreated(OnObjectCreate<BookDto> event) {
    log.info("Book entity created with id: {}", event.entityId());
  }

  /**
   * Handles book update events.
   *
   * <p>Logs the previous state of the book if it is available.
   */
  @EventListener
  public void onUpdate(OnObjectUpdate<BookDto> event) {
    log.info("Book entity updated with id: {}", event.entityId());

    if (event.isPreviousKnown()) {
      log.info("Previous State: {}", event.getPrevious());
    }
  }

  /** Handles book deletion events. */
  @EventListener
  public void afterDelete(OnObjectDelete<BookDto> event) {
    log.info("Book entity deleted with id: {}", event.entityId());
  }
}
