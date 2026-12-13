package projekat.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import projekat.model.Ispit;

public interface IspitRepository extends JpaRepository<Ispit, Long> {

    // Pronalazenje ispita prema ispitnom roku.
    Page<Ispit> findByIspitniRok_Id(Long rokId, Pageable pageable);
}