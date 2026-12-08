package com.rahul.readingtracker.book;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserBookRepository extends JpaRepository<UserBook, Long> {
    boolean existsByUserIdAndBookId(Long userId, Long bookId);

    Optional<UserBook> findByIdAndUserId(Long id, Long userId);

    boolean existsByIdAndUserId(Long id, Long userId);

    List<UserBook> findByUserIdAndShelfAndFinishedAtGreaterThanEqualAndFinishedAtLessThan(
            Long userId,
            Shelf shelf,
            LocalDate startDate,
            LocalDate endDate);

    List<UserBook> findByUserIdAndRatingIsNotNull(Long userId);

    long countByUserIdAndShelfAndFinishedAtGreaterThanEqualAndFinishedAtLessThan(
            Long userId,
            Shelf shelf,
            LocalDate startDate,
            LocalDate endDate);

    @Query("""
        select ub from UserBook ub
        where ub.user.id = :userId
          and (:shelf is null or ub.shelf = :shelf)
          and (:rating is null or ub.rating = :rating)
          and (
              cast(:author as string) is null
              or lower(ub.book.author) like lower(concat('%', cast(:author as string), '%'))
          )
          and (
              cast(:search as string) is null
              or lower(ub.book.title) like lower(concat('%', cast(:search as string), '%'))
              or lower(ub.book.author) like lower(concat('%', cast(:search as string), '%'))
          )
        """)
    Page<UserBook> searchLibrary(
            @Param("userId") Long userId,
            @Param("shelf") Shelf shelf,
            @Param("rating") Integer rating,
            @Param("author") String author,
            @Param("search") String search,
            Pageable pageable
    );

    @Query("""
        select count(ub) from UserBook ub
        where ub.user.id = :userId
          and ub.shelf = com.rahul.readingtracker.book.Shelf.READ
          and ub.finishedAt >= :startDate
          and ub.finishedAt < :endDate
        """)
    long countFinishedByUserBetween(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
