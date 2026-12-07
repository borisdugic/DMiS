package rs.reservations.catalog.internal;

import org.springframework.data.jpa.domain.Specification;

/**
 * Specification = jedan uslov WHERE dela, napisan u Javi.
 * Uslovi se slažu sa and(...), a null filter se jednostavno preskače.
 * Tako jedna metoda pokriva sve kombinacije filtera bez pisanja posebnog upita za svaku.
 */
final class ResourceSpecifications {

    private ResourceSpecifications() { }

    static Specification<Resource> activeOnly(Boolean activeOnly) {
        return (root, query, cb) -> Boolean.FALSE.equals(activeOnly) ? null : cb.isTrue(root.get("active"));
    }

    static Specification<Resource> inCategory(Long categoryId) {
        return (root, query, cb) -> categoryId == null ? null
                : cb.equal(root.get("category").get("id"), categoryId);
    }

    static Specification<Resource> minCapacity(Integer min) {
        return (root, query, cb) -> min == null ? null
                : cb.greaterThanOrEqualTo(root.get("capacity"), min);
    }

    static Specification<Resource> textContains(String q) {
        return (root, query, cb) -> {
            if (q == null || q.isBlank()) return null;
            String like = "%" + q.trim().toLowerCase() + "%";
            return cb.or(cb.like(cb.lower(root.get("name")), like),
                         cb.like(cb.lower(root.get("inventoryCode")), like),
                         cb.like(cb.lower(root.get("location")), like));
        };
    }
}
