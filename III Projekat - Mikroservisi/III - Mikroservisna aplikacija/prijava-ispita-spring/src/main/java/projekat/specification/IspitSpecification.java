package projekat.specification;

import org.springframework.data.jpa.domain.Specification;
import projekat.model.Ispit;

public class IspitSpecification {

    // Formiranje uslova za filtriranje ispita prema ispitnom roku.
    public static Specification<Ispit> poIspitnomRoku(Long rokId) {

        return (root, query, criteriaBuilder) -> {

            if (rokId == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(
                    root.get("ispitniRok").get("id"),
                    rokId
            );
        };
    }
}