package com.euphorie.market.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.euphorie.market.entity.Subscription;

public interface SubscriptionRepository
        extends JpaRepository<Subscription, Long> {
            // N+1 problem ! 
    @Query("""
        SELECT sub
        FROM Subscription sub
        JOIN FETCH sub.symbol
        WHERE sub.userId = :userId
    """)
    List<Subscription> findSubsByUserId(@Param("userId") Long userId);

    @Modifying 
    @Query("""
        DELETE FROM Subscription sub
        WHERE sub.userId = :userId
        AND sub.symbol.symbolName IN :symbolNames 
    """)
    void deleteSubscriptions(
        @Param("userId") Long userId,
        @Param("symbolNames") Set<String > symbolNames 
    );

 
}