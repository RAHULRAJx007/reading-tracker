package com.rahul.readingtracker.progress;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReadingProgressRepository extends JpaRepository<ReadingProgress, Long> {
    List<ReadingProgress> findByUserBookIdOrderByRecordedAtDesc(Long userBookId);

    List<ReadingProgress>
    findAllByUserBookIdAndUserBookUserIdOrderByRecordedAtAsc(
            Long userBookId,
            Long userId);

    @Query("""
        select coalesce(sum(rp.pagesRead), 0)
        from ReadingProgress rp
        where rp.userBook.user.id = :userId
          and rp.recordedAt >= :start
          and rp.recordedAt < :end
        """)
    long sumPagesReadBetween(
            @Param("userId") Long userId,
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end);
}
