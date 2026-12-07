package rs.reservations.catalog.internal;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ResourceRepository extends JpaRepository<Resource, Long>, JpaSpecificationExecutor<Resource> {

    boolean existsByInventoryCodeIgnoreCase(String inventoryCode);

    /** Dinamička pretraga (Specification) + kategorija u istom upitu (nema N+1). */
    @Override
    @EntityGraph(attributePaths = "category")
    Page<Resource> findAll(Specification<Resource> spec, Pageable pageable);

    @EntityGraph(attributePaths = "category")
    Optional<Resource> findWithCategoryById(Long id);

    /** Pesimističko zaključavanje: SELECT ... FOR UPDATE – drugi zahtev za isti red čeka. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Resource r JOIN FETCH r.category WHERE r.id = :id")
    Optional<Resource> findByIdForUpdate(@Param("id") Long id);
}
