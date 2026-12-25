package rs.reservations.catalog.internal;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import rs.reservations.catalog.CatalogApi;
import rs.reservations.catalog.internal.CatalogDtos.*;
import rs.reservations.shared.Exceptions.BusinessRuleException;
import rs.reservations.shared.Exceptions.NotFoundException;
import rs.reservations.shared.Exceptions.PreconditionFailedException;
import rs.reservations.shared.PageResponse;

import java.util.List;
import java.util.Objects;

import static rs.reservations.catalog.internal.ResourceSpecifications.*;

@Service
@Transactional(readOnly = true)
public class CatalogService implements CatalogApi {

    static final String RESOURCE_CACHE = "resources";

    private final CategoryRepository categoryRepository;
    private final ResourceRepository resourceRepository;
    private final CatalogMapper mapper;

    public CatalogService(CategoryRepository categoryRepository, ResourceRepository resourceRepository,
                          CatalogMapper mapper) {
        this.categoryRepository = categoryRepository;
        this.resourceRepository = resourceRepository;
        this.mapper = mapper;
    }

    // ---------------------------------------------------------------- CatalogApi (za druge module)

    /** Prvi poziv ide u bazu, svaki sledeći za isti id čita se iz keša (memorije). */
    @Override
    @Cacheable(cacheNames = RESOURCE_CACHE, key = "#id")
    public ResourceSummary getResource(Long id) {
        return mapper.toSummary(findResource(id));
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public ResourceSummary lockActiveResource(Long id) {
        Resource r = resourceRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException("Resurs", id));
        if (!r.isActive()) {
            throw new BusinessRuleException("Resurs '" + r.getName() + "' nije aktivan i ne može se rezervisati");
        }
        return mapper.toSummary(r);
    }

    // Vežba 7 – Pronalaženje aktivnih resursa prema kategoriji.
    @Override
    public List<ResourceSummary> findActiveResources(Long categoryId) {
        Specification<Resource> spec = Specification.allOf(
                activeOnly(true), inCategory(categoryId));

        return resourceRepository.findAll(spec)
                .stream()
                .map(mapper::toSummary)
                .toList();
    }

    // ---------------------------------------------------------------- kategorije

    public List<CategoryResponse> findAllCategories() {
        return categoryRepository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public CategoryResponse createCategory(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new BusinessRuleException("Kategorija '" + request.name() + "' već postoji");
        }
        return mapper.toResponse(categoryRepository.save(new Category(request.name().trim(), request.description())));
    }

    // ---------------------------------------------------------------- resursi

    public PageResponse<ResourceResponse> search(String q, Long categoryId, Integer minCapacity,
                                                 Boolean activeOnly, Pageable pageable) {
        Specification<Resource> spec = Specification.allOf(
                activeOnly(activeOnly), inCategory(categoryId), minCapacity(minCapacity), textContains(q));
        return PageResponse.of(resourceRepository.findAll(spec, pageable).map(mapper::toResponse));
    }

    public ResourceResponse findById(Long id) {
        return mapper.toResponse(findResource(id));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ResourceResponse create(ResourceRequest request) {
        if (resourceRepository.existsByInventoryCodeIgnoreCase(request.inventoryCode().trim())) {
            throw new BusinessRuleException("Inventarski broj '" + request.inventoryCode() + "' je zauzet");
        }
        Resource r = new Resource();
        mapper.updateEntity(request, r);
        r.setCategory(findCategory(request.categoryId()));
        return mapper.toResponse(resourceRepository.save(r));
    }

    /**
     * Izmena sa proverom verzije (ETag / If-Match).
     * Ako je klijent poslao verziju koju je video, a u bazi je u međuvremenu novija → 412.
     */
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    @CacheEvict(cacheNames = RESOURCE_CACHE, key = "#id")
    public ResourceResponse update(Long id, ResourceRequest request, Long expectedVersion) {
        Resource r = findResource(id);
        if (expectedVersion != null && !Objects.equals(expectedVersion, r.getVersion())) {
            throw new PreconditionFailedException("Očekivana verzija " + expectedVersion
                    + ", a trenutna je " + r.getVersion() + ". Učitajte resurs ponovo.");
        }
        boolean codeChanged = !r.getInventoryCode().equalsIgnoreCase(request.inventoryCode().trim());
        if (codeChanged && resourceRepository.existsByInventoryCodeIgnoreCase(request.inventoryCode().trim())) {
            throw new BusinessRuleException("Inventarski broj '" + request.inventoryCode() + "' je zauzet");
        }
        mapper.updateEntity(request, r);
        r.setCategory(findCategory(request.categoryId()));
        resourceRepository.flush();   // da bi odgovor imao novu verziju
        return mapper.toResponse(r);
    }

    /** Soft delete: resurs ostaje u bazi, ali se više ne može rezervisati. */
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    @CacheEvict(cacheNames = RESOURCE_CACHE, key = "#id")
    public void deactivate(Long id) {
        findResource(id).setActive(false);
    }

    private Resource findResource(Long id) {
        return resourceRepository.findWithCategoryById(id).orElseThrow(() -> new NotFoundException("Resurs", id));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id).orElseThrow(() -> new NotFoundException("Kategorija", id));
    }
}