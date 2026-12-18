package com.airport.cms;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "cms_media_item")
@Getter
@Setter
@NoArgsConstructor
public class CmsMediaItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String category;

    @Column(name = "title_fr", nullable = false, length = 160)
    private String titleFr;

    @Column(name = "title_en", nullable = false, length = 160)
    private String titleEn;

    @Column(name = "title_ar", nullable = false, length = 160)
    private String titleAr;

    @Column(name = "caption_fr", length = 320)
    private String captionFr;

    @Column(name = "caption_en", length = 320)
    private String captionEn;

    @Column(name = "caption_ar", length = 320)
    private String captionAr;

    @Column(name = "image_url", nullable = false, length = 255)
    private String imageUrl;

    @Column(name = "source_attribution", nullable = false, length = 255)
    private String sourceAttribution;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    @Column(nullable = false)
    private Boolean active = true;
}
