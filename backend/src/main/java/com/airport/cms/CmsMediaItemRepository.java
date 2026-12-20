package com.airport.cms;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CmsMediaItemRepository extends JpaRepository<CmsMediaItem, Long> {
    List<CmsMediaItem> findByActiveTrueOrderByCategoryAscSortOrderAscIdAsc();
    List<CmsMediaItem> findAllByOrderByCategoryAscSortOrderAscIdAsc();
}
