package com.ecommerce.loyalty.repository;

import com.ecommerce.loyalty.model.LoyaltyTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface LoyaltyTransactionRepository extends JpaRepository<LoyaltyTransaction, Long> {

    Optional<LoyaltyTransaction> findByTransactionId(String transactionId);

    Page<LoyaltyTransaction> findByUserIdOrderByTimestampDesc(String userId, Pageable pageable);

    @Query("SELECT lt FROM LoyaltyTransaction lt " +
           "WHERE lt.userId = :userId " +
           "AND lt.timestamp BETWEEN :startDate AND :endDate " +
           "ORDER BY lt.timestamp DESC")
    Page<LoyaltyTransaction> findByUserIdAndDateRange(@Param("userId") String userId,
                                                      @Param("startDate") LocalDateTime startDate,
                                                      @Param("endDate") LocalDateTime endDate,
                                                      Pageable pageable);

    @Query("SELECT lt FROM LoyaltyTransaction lt " +
           "WHERE lt.userId = :userId " +
           "AND lt.type = :type " +
           "ORDER BY lt.timestamp DESC")
    Page<LoyaltyTransaction> findByUserIdAndType(@Param("userId") String userId,
                                                 @Param("type") LoyaltyTransaction.TransactionType type,
                                                 Pageable pageable);
}