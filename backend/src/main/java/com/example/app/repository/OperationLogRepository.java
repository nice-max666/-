package com.example.app.repository;

import com.example.app.entity.OperationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OperationLogRepository extends JpaRepository<OperationLog, Long> {
    List<OperationLog> findByUserIdOrderByCreatedAtDesc(String userId);
    List<OperationLog> findByModuleOrderByCreatedAtDesc(String module);
    List<OperationLog> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime start, LocalDateTime end);

    @Query("SELECT l FROM OperationLog l WHERE " +
           "(:userId IS NULL OR l.userId = :userId) AND " +
           "(:module IS NULL OR l.module = :module) AND " +
           "(:startTime IS NULL OR l.createdAt >= :startTime) AND " +
           "(:endTime IS NULL OR l.createdAt <= :endTime) " +
           "ORDER BY l.createdAt DESC")
    List<OperationLog> searchLogs(@Param("userId") String userId,
                                  @Param("module") String module,
                                  @Param("startTime") LocalDateTime startTime,
                                  @Param("endTime") LocalDateTime endTime);

    @Query("SELECT l.module, COUNT(l), MAX(l.createdAt) FROM OperationLog l GROUP BY l.module")
    List<Object[]> getModuleStatistics();
}