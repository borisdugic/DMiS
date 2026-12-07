package rs.reservations;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModule;
import org.springframework.modulith.core.ApplicationModules;

import java.util.stream.Collectors;

/**
 * Proverava granice modula (Spring Modulith):
 *  - nijedan modul ne sme da koristi ".internal" klase drugog modula,
 *  - zavisnosti između modula ne smeju da prave krug.
 * Pokušajte: u ReservationService ubacite ResourceRepository iz catalog.internal → ovaj test pada.
 */
class ModularityTest {

    private final ApplicationModules modules = ApplicationModules.of(ReservationsApplication.class);

    @Test
    void modulesRespectTheirBoundaries() {
        modules.verify();
    }

    @Test
    void printModules() {
        modules.forEach(module -> {
            System.out.println(module);                                   // isti ispis kao ranije
            String deps = module.getDirectDependencies(modules)           // od kojih modula zavisi
                    .uniqueModules()                                      // svaki modul samo jednom
                    .map(ApplicationModule::getName)                      // samo ime modula
                    .sorted()
                    .collect(Collectors.joining(", "));
            System.out.println("> Zavisi od: " + (deps.isEmpty() ? "nijednog modula" : deps));
            System.out.println();                                         // prazan red između blokova
        });
    }
}