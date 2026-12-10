package com.brandonsimon.recipefinder.repository;

import com.brandonsimon.recipefinder.model.SearchHistory;
import com.brandonsimon.recipefinder.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {

    List<SearchHistory> findTop50ByUserOrderBySearchedAtDesc(User user);

    @Modifying
    @Query("delete from SearchHistory h where h.user = :user")
    int deleteAllByUser(@Param("user") User user);
}
