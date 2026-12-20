package com.airport.cms;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CmsFaqItemRepository extends JpaRepository<CmsFaqItem, Long> {
    List<CmsFaqItem> findByLocaleAndActiveTrueOrderBySortOrderAscIdAsc(String locale);
    List<CmsFaqItem> findAllByOrderByLocaleAscSortOrderAscIdAsc();
}
