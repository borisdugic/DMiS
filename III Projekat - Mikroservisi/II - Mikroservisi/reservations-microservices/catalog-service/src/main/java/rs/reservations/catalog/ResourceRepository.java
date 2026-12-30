package rs.reservations.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ResourceRepository extends JpaRepository<Resource, Long> {

    @Query("""
            select r from Resource r join fetch r.category c
            where (:activeOnly = false or r.active = true)
              and (:categoryId is null or c.id = :categoryId)
              and (:minCapacity is null or r.capacity >= :minCapacity)
              and (:q is null or lower(r.name) like lower(concat('%', :q, '%')))
            order by r.name
            """)
    List<Resource> search(@Param("q") String q,
                          @Param("categoryId") Long categoryId,
                          @Param("minCapacity") Integer minCapacity,
                          @Param("activeOnly") boolean activeOnly);

    @Query("select r from Resource r join fetch r.category where r.id = :id")
    Optional<Resource> findWithCategory(@Param("id") Long id);

    boolean existsByInventoryCodeIgnoreCase(String inventoryCode);
}
