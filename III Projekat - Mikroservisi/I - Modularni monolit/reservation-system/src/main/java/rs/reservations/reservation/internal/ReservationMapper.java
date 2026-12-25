package rs.reservations.reservation.internal;

import org.mapstruct.Mapper;
import rs.reservations.reservation.internal.ReservationDtos.ReservationResponse;

/** Sva polja imaju ista imena u entitetu i DTO-u, pa nije potreban nijedan @Mapping. */
@Mapper
public interface ReservationMapper {

    ReservationResponse toResponse(Reservation reservation);
}
