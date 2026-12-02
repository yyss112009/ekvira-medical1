package com.ekvira.medical.repository;

import com.ekvira.medical.model.ShortListItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShortListItemRepository extends JpaRepository<ShortListItem, Long> {
    List<ShortListItem> findAllByOrderByIdDesc();
    boolean existsByItemNameIgnoreCaseAndStatus(String itemName, String status);
    boolean existsByItemNameIgnoreCaseAndStatusIn(String itemName, List<String> statuses);
    java.util.Optional<ShortListItem> findFirstByItemNameIgnoreCaseAndStatus(String itemName, String status);
}
