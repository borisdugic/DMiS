package rs.reservations.reservation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import rs.reservations.catalog.CatalogApi;
import rs.reservations.catalog.CatalogApi.ResourceSummary;
import rs.reservations.reservation.internal.*;
import rs.reservations.reservation.internal.ReservationDtos.CreateReservationRequest;
import rs.reservations.shared.Exceptions.BusinessRuleException;
import rs.reservations.user.UserApi;
import rs.reservations.user.UserApi.Role;
import rs.reservations.user.UserApi.UserSummary;

import java.time.*;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit test servisa sa Mockito-m: baza, katalog i korisnici su lažni objekti (mock).
 * Testiramo SAMO pravila u ReservationService – brzo, bez Spring-a i bez baze.
 * Napomena: @PreAuthorize ovde ne radi (nema Spring-a) – uloge proverava integracioni test.
 */
@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    static final UserSummary ANA = new UserSummary(1L, "ana", "Ana Petrović", "ana@firma.rs", Role.USER);
    static final UserSummary JELENA = new UserSummary(3L, "jelena", "Jelena Simić", "jelena@firma.rs", Role.APPROVER);
    static final ResourceSummary SALA_A = new ResourceSummary(1L, "Sala A", "SALA-A", "Prizemlje", 20, "Sale");

    @Mock ReservationRepository repository;
    @Mock CatalogApi catalogApi;
    @Mock UserApi userApi;
    @Mock ApplicationEventPublisher events;

    /** Fiksni sat: "sada" je uvek 2. novembar 2026. u 9:00 – test daje isti rezultat svakog dana. */
    final Clock clock = Clock.fixed(Instant.parse("2026-11-02T08:00:00Z"), ZoneId.of("Europe/Belgrade"));
    final LocalDateTime tomorrow10h = LocalDateTime.of(2026, 11, 3, 10, 0);

    ReservationService service;

    @BeforeEach
    void setUp() {
        service = new ReservationService(repository, catalogApi, userApi, events,
                Mappers.getMapper(ReservationMapper.class),
                new ReservationProperties(Duration.ofHours(72), 3, Duration.ofMinutes(30)), clock);
    }

    @Test
    void create_savesPendingReservationAndPublishesEvent() {
        // Arrange
        when(userApi.currentUser()).thenReturn(ANA);
        when(repository.countByUserIdAndStatusIn(eq(1L), any())).thenReturn(0L);
        when(catalogApi.lockActiveResource(1L)).thenReturn(SALA_A);
        when(repository.existsOverlapping(eq(1L), any(), any(), any())).thenReturn(false);
        when(repository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        var response = service.create(new CreateReservationRequest(1L, tomorrow10h, tomorrow10h.plusHours(2), "Sastanak"));

        // Assert
        assertThat(response.status()).isEqualTo(ReservationStatus.PENDING);
        ArgumentCaptor<ReservationStatusChangedEvent> captor = ArgumentCaptor.forClass(ReservationStatusChangedEvent.class);
        verify(events).publishEvent(captor.capture());
        assertThat(captor.getValue().newStatus()).isEqualTo(ReservationStatus.PENDING);
        assertThat(captor.getValue().previousStatus()).isNull();
        assertThat(captor.getValue().userEmail()).isEqualTo("ana@firma.rs");
    }

    @Test
    void create_rejectsOverlappingTerm() {
        when(userApi.currentUser()).thenReturn(ANA);
        when(repository.countByUserIdAndStatusIn(eq(1L), any())).thenReturn(0L);
        when(catalogApi.lockActiveResource(1L)).thenReturn(SALA_A);
        when(repository.existsOverlapping(eq(1L), any(), any(), any())).thenReturn(true);

        assertThatThrownBy(() -> service.create(
                new CreateReservationRequest(1L, tomorrow10h, tomorrow10h.plusHours(2), null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("već rezervisan");

        verify(repository, never()).save(any());
        verifyNoInteractions(events);          // neuspeh = nema događaja
    }

    @Test
    void create_rejectsTooLongReservation() {
        when(userApi.currentUser()).thenReturn(ANA);

        assertThatThrownBy(() -> service.create(
                new CreateReservationRequest(1L, tomorrow10h, tomorrow10h.plusHours(73), null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("najviše 72");

        verifyNoInteractions(catalogApi);      // ni ne stižemo do zaključavanja resursa
    }

    // Vežba 6 – Provera minimalnog trajanja rezervacije.
    @Test
    void create_rejectsTooShortReservation() {
        when(userApi.currentUser()).thenReturn(ANA);

        assertThatThrownBy(() -> service.create(
                new CreateReservationRequest(1L, tomorrow10h, tomorrow10h.plusMinutes(15), null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("najmanje 30");

        verifyNoInteractions(catalogApi);
        verifyNoInteractions(repository);
        verifyNoInteractions(events);
    }

    @Test
    void create_rejectsWhenUserHasTooManyActiveReservations() {
        when(userApi.currentUser()).thenReturn(ANA);
        when(repository.countByUserIdAndStatusIn(eq(1L), any())).thenReturn(3L);

        assertThatThrownBy(() -> service.create(
                new CreateReservationRequest(1L, tomorrow10h, tomorrow10h.plusHours(1), null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("najviše 3");
    }

    @Test
    void approve_ownReservationIsNotAllowed() {
        Reservation own = Reservation.create(SALA_A, JELENA, tomorrow10h, tomorrow10h.plusHours(1), null);
        when(userApi.currentUser()).thenReturn(JELENA);
        when(repository.findById(7L)).thenReturn(Optional.of(own));

        assertThatThrownBy(() -> service.approve(7L, "ok"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("sopstvenoj");
        assertThat(own.getStatus()).isEqualTo(ReservationStatus.PENDING);
    }
}