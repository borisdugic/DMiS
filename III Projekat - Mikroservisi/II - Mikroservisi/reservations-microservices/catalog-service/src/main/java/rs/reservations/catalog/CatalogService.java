package rs.reservations.catalog;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.reservations.common.BusinessRuleException;
import rs.reservations.common.NotFoundException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CatalogService {

    private static final Logger log = LoggerFactory.getLogger(CatalogService.class);

    private final ResourceRepository resources;
    private final CategoryRepository categories;
    private final ApplicationEventPublisher publisher;

    public CatalogService(ResourceRepository resources,
                          CategoryRepository categories,
                          ApplicationEventPublisher publisher) {
        this.resources = resources;
        this.categories = categories;
        this.publisher = publisher;
    }

    public List<CatalogDtos.CategoryResponse> categories() {
        return categories.findAllByOrderByNameAsc().stream()
                .map(CatalogDtos.CategoryResponse::from).toList();
    }

    public List<CatalogDtos.ResourceResponse> search(String q, Long categoryId, Integer minCapacity, boolean activeOnly) {
        String text = (q == null || q.isBlank()) ? null : q.trim();
        return resources.search(text, categoryId, minCapacity, activeOnly).stream()
                .map(CatalogDtos.ResourceResponse::from).toList();
    }

    public CatalogDtos.ResourceResponse get(Long id) {
        log.info("Čitanje resursa {}", id);
        return resources.findWithCategory(id)
                .map(CatalogDtos.ResourceResponse::from)
                .orElseThrow(() -> new NotFoundException("Resurs", id));
    }

    @Transactional
    public CatalogDtos.ResourceResponse create(CatalogDtos.ResourceRequest request) {
        if (resources.existsByInventoryCodeIgnoreCase(request.inventoryCode())) {
            throw new BusinessRuleException(
                    "Inventarski broj " + request.inventoryCode() + " već postoji");
        }

        Resource resource = new Resource();
        apply(resource, request);
        Resource saved = resources.save(resource);

        log.info("Kreiran resurs {} ({})", saved.getId(), saved.getName());

        return CatalogDtos.ResourceResponse.from(saved);
    }

    @Transactional
    public CatalogDtos.ResourceResponse update(Long id, CatalogDtos.ResourceRequest request) {
        Resource resource = resources.findWithCategory(id)
                .orElseThrow(() -> new NotFoundException("Resurs", id));

        if (!resource.getInventoryCode().equalsIgnoreCase(request.inventoryCode())
                && resources.existsByInventoryCodeIgnoreCase(request.inventoryCode())) {
            throw new BusinessRuleException(
                    "Inventarski broj " + request.inventoryCode() + " već postoji");
        }

        apply(resource, request);

        return CatalogDtos.ResourceResponse.from(resources.saveAndFlush(resource));
    }

    /** Resurs se ne briše, nego deaktivira. */
    @Transactional
    public void deactivate(Long id) {
        Resource resource = resources.findById(id)
                .orElseThrow(() -> new NotFoundException("Resurs", id));

        if (resource.isActive()) {
            resource.setActive(false);

            publisher.publishEvent(new ResourceDeactivatedEvent(
                    resource.getId(),
                    resource.getName(),
                    LocalDateTime.now()));

            log.info("Deaktiviran resurs {}", id);
        }
    }

    private void apply(Resource resource, CatalogDtos.ResourceRequest request) {
        Category category = categories.findById(request.categoryId())
                .orElseThrow(() -> new NotFoundException("Kategorija", request.categoryId()));

        resource.setName(request.name().trim());
        resource.setInventoryCode(request.inventoryCode().trim());
        resource.setDescription(request.description());
        resource.setLocation(request.location());
        resource.setCapacity(request.capacity());
        resource.setCategory(category);
    }
}