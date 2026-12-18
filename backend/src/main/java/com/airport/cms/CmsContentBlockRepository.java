package com.airport.cms;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CmsContentBlockRepository extends JpaRepository<CmsContentBlock, Long> {
    List<CmsContentBlock> findByLocaleOrderBySectionKeyAsc(String locale);
    Optional<CmsContentBlock> findBySectionKeyAndLocale(String sectionKey, String locale);
}
