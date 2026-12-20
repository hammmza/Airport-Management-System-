package com.airport.cms;

import com.airport.common.exception.ResourceNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
public class CmsController {

    private final CmsContentBlockRepository blockRepo;
    private final CmsFaqItemRepository faqRepo;
    private final CmsMediaItemRepository mediaRepo;

    public CmsController(CmsContentBlockRepository blockRepo,
                         CmsFaqItemRepository faqRepo,
                         CmsMediaItemRepository mediaRepo) {
        this.blockRepo = blockRepo;
        this.faqRepo = faqRepo;
        this.mediaRepo = mediaRepo;
    }

    // ---------- Public read-only endpoints ----------

    @GetMapping("/api/public/cms/blocks")
    public List<CmsContentBlock> publicBlocks(@RequestParam(defaultValue = "fr") String locale) {
        return blockRepo.findByLocaleOrderBySectionKeyAsc(normalizeLocale(locale));
    }

    @GetMapping("/api/public/cms/faqs")
    public List<CmsFaqItem> publicFaqs(@RequestParam(defaultValue = "fr") String locale) {
        return faqRepo.findByLocaleAndActiveTrueOrderBySortOrderAscIdAsc(normalizeLocale(locale));
    }

    @GetMapping("/api/public/cms/gallery")
    public List<CmsMediaItem> publicGallery() {
        return mediaRepo.findByActiveTrueOrderByCategoryAscSortOrderAscIdAsc();
    }

    // ---------- Staff CMS management endpoints (protected by CMS_GERER) ----------

    @GetMapping("/api/cms/blocks")
    public List<CmsContentBlock> allBlocks() {
        return blockRepo.findAll();
    }

    @PutMapping("/api/cms/blocks/{id}")
    public CmsContentBlock updateBlock(@PathVariable Long id, @Valid @RequestBody BlockRequest req) {
        CmsContentBlock block = blockRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bloc CMS", id));
        block.setTitle(req.title().trim());
        block.setSubtitle(req.subtitle());
        block.setBody(req.body());
        block.setUpdatedAt(LocalDateTime.now());
        return blockRepo.save(block);
    }

    @GetMapping("/api/cms/faqs")
    public List<CmsFaqItem> allFaqs() {
        return faqRepo.findAllByOrderByLocaleAscSortOrderAscIdAsc();
    }

    @PostMapping("/api/cms/faqs")
    @ResponseStatus(HttpStatus.CREATED)
    public CmsFaqItem createFaq(@Valid @RequestBody FaqRequest req) {
        CmsFaqItem item = new CmsFaqItem();
        applyFaq(item, req);
        return faqRepo.save(item);
    }

    @PutMapping("/api/cms/faqs/{id}")
    public CmsFaqItem updateFaq(@PathVariable Long id, @Valid @RequestBody FaqRequest req) {
        CmsFaqItem item = faqRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FAQ", id));
        applyFaq(item, req);
        return faqRepo.save(item);
    }

    @DeleteMapping("/api/cms/faqs/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFaq(@PathVariable Long id) {
        faqRepo.deleteById(id);
    }

    @GetMapping("/api/cms/gallery")
    public List<CmsMediaItem> allMedia() {
        return mediaRepo.findAllByOrderByCategoryAscSortOrderAscIdAsc();
    }

    @PostMapping("/api/cms/gallery")
    @ResponseStatus(HttpStatus.CREATED)
    public CmsMediaItem createMedia(@Valid @RequestBody MediaRequest req) {
        CmsMediaItem item = new CmsMediaItem();
        applyMedia(item, req);
        return mediaRepo.save(item);
    }

    @PutMapping("/api/cms/gallery/{id}")
    public CmsMediaItem updateMedia(@PathVariable Long id, @Valid @RequestBody MediaRequest req) {
        CmsMediaItem item = mediaRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Média", id));
        applyMedia(item, req);
        return mediaRepo.save(item);
    }

    @DeleteMapping("/api/cms/gallery/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMedia(@PathVariable Long id) {
        mediaRepo.deleteById(id);
    }

    private static void applyFaq(CmsFaqItem item, FaqRequest req) {
        item.setCategory(req.category().trim().toUpperCase());
        item.setLocale(normalizeLocale(req.locale()));
        item.setQuestion(req.question().trim());
        item.setAnswer(req.answer().trim());
        item.setSortOrder(req.sortOrder() != null ? req.sortOrder() : 0);
        item.setActive(req.active() == null || req.active());
    }

    private static void applyMedia(CmsMediaItem item, MediaRequest req) {
        item.setCategory("DESTINATION".equalsIgnoreCase(req.category()) ? "DESTINATION" : "AIRPORT");
        item.setTitleFr(req.titleFr().trim());
        item.setTitleEn(req.titleEn().trim());
        item.setTitleAr(req.titleAr().trim());
        item.setCaptionFr(req.captionFr());
        item.setCaptionEn(req.captionEn());
        item.setCaptionAr(req.captionAr());
        item.setImageUrl(req.imageUrl().trim());
        item.setSourceAttribution(req.sourceAttribution().trim());
        item.setSortOrder(req.sortOrder() != null ? req.sortOrder() : 0);
        item.setActive(req.active() == null || req.active());
    }

    private static String normalizeLocale(String locale) {
        if ("en".equalsIgnoreCase(locale) || "ar".equalsIgnoreCase(locale)) {
            return locale.toLowerCase();
        }
        return "fr";
    }

    public record BlockRequest(@NotBlank @Size(max = 200) String title,
                               @Size(max = 400) String subtitle,
                               String body) {
    }

    public record FaqRequest(@NotBlank @Size(max = 40) String category,
                             @NotBlank @Size(max = 5) String locale,
                             @NotBlank @Size(max = 300) String question,
                             @NotBlank String answer,
                             Integer sortOrder,
                             Boolean active) {
    }

    public record MediaRequest(@NotBlank String category,
                               @NotBlank @Size(max = 160) String titleFr,
                               @NotBlank @Size(max = 160) String titleEn,
                               @NotBlank @Size(max = 160) String titleAr,
                               @Size(max = 320) String captionFr,
                               @Size(max = 320) String captionEn,
                               @Size(max = 320) String captionAr,
                               @NotBlank @Size(max = 255) String imageUrl,
                               @NotBlank @Size(max = 255) String sourceAttribution,
                               Integer sortOrder,
                               Boolean active) {
    }
}
