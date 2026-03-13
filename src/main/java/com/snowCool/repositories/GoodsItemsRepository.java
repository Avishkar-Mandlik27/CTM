package com.snowCool.repositories;


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.snowCool.model.GoodsItems;

@Repository
public interface GoodsItemsRepository extends JpaRepository<GoodsItems , Integer> {
    Optional<GoodsItems> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
    
    @Query("SELECT g.name FROM GoodsItems g WHERE g.name IS NOT NULL AND TRIM(g.name) != '' ORDER BY g.name ASC")
    List<String> findAllProductNames();
    
    @Query("SELECT DISTINCT g.name FROM GoodsItems g WHERE g.name IS NOT NULL ORDER BY g.name ASC")
    List<String> findAllNames();
}
