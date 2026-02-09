package com.ecommerce.loyalty.repository;

import com.ecommerce.loyalty.model.LoyaltyPoints;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LoyaltyPointsRepository extends JpaRepository<LoyaltyPoints, Long> {

    @Query("SELECT COALESCE(SUM(lp.points), 0) FROM LoyaltyPoints lp " +
           "WHERE lp.userId = :userId " +
           "AND lp.status = 'ACTIVE' " +
           "AND lp.expirationDate > :currentDate")
    Integer findActivePointsBalanceByUserId(@Param("userId") String userId, 
                                            @Param("currentDate") LocalDateTime currentDate);

    @Query("SELECT lp FROM LoyaltyPoints lp " +
           "WHERE lp.userId = :userId " +
           "AND lp.status = 'ACTIVE' " +
           "AND lp.expirationDate > :currentDate " +
           "AND lp.expirationDate <= :futureDate " +
           "ORDER BY lp.expirationDate ASC")
    List<LoyaltyPoints> findExpiringPointsByUserId(@Param("userId") String userId,
                                                   @Param("currentDate") LocalDateTime currentDate,
                                                   @Param("futureDate") LocalDateTime futureDate);

    @Query("SELECT lp FROM LoyaltyPoints lp " +
           "WHERE lp.userId = :userId " +
           "AND lp.status = 'ACTIVE' " +
           "AND lp.expirationDate > :currentDate " +
           "ORDER BY lp.expirationDate ASC")
    List<LoyaltyPoints> findActivePointsByUserId(@Param("userId") String userId,
                                                 @Param("currentDate") LocalDateTime currentDate);

    @Query("SELECT lp FROM LoyaltyPoints lp " +
           "WHERE lp.status = 'ACTIVE' " +
           "AND lp.expirationDate <= :currentDate")
    List<LoyaltyPoints> findExpiredPoints(@Param("currentDate") LocalDateTime currentDate);

    List<LoyaltyPoints> findByUserIdOrderByCreatedAtDesc(String userId);
}