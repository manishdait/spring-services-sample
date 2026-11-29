package com.example.springsamples.core.repository;

import com.example.springsamples.core.entity.BookEntity;
import com.openelements.spring.base.data.EntityRepository;

/**
 * Repository for managing {@link BookEntity} persistence operations.
 *
 * <p>Extends {@link EntityRepository} from spring-services-core to provide standard CRUD
 * operations.
 */
public interface BookRepository extends EntityRepository<BookEntity> {}
