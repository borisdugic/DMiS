package rs.reservations.catalog;

import java.util.List;

/**
 * Javni API modula "catalog" – jedino što modul "reservation" sme da koristi.
 * U fazi 2 (mikroservisi) ovaj interfejs postaje HTTP poziv ka catalog-service-u.
 */
public interface CatalogApi {

    /** Podaci o resursu (keširano). */
    ResourceSummary getResource(Long id);

    /**
     * Učitava aktivan resurs i ZAKLJUČAVA njegov red u bazi do kraja tekuće transakcije
     * (SELECT ... FOR UPDATE). Tako se dve rezervacije istog resursa obrađuju jedna za drugom.
     * Mora se pozvati unutar postojeće transakcije.
     */
    ResourceSummary lockActiveResource(Long id);


    //Vežba 7 – Vraća aktivne resurse iz određene kategorije.
    List<ResourceSummary> findActiveResources(Long categoryId);

    record ResourceSummary(Long id, String name, String inventoryCode, String location,
                           Integer capacity, String categoryName) { }
}