package rs.reservations.catalog.internal;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import rs.reservations.catalog.CatalogApi.ResourceSummary;
import rs.reservations.catalog.internal.CatalogDtos.CategoryResponse;
import rs.reservations.catalog.internal.CatalogDtos.ResourceRequest;
import rs.reservations.catalog.internal.CatalogDtos.ResourceResponse;

/**
 * MapStruct: pišemo samo interfejs, a implementaciju (CatalogMapperImpl) generiše
 * kompajler – pogledajte target/generated-sources/annotations posle build-a.
 * Polja istog imena mapiraju se sama; @Mapping opisuje samo izuzetke.
 */
@Mapper
public interface CatalogMapper {

    CategoryResponse toResponse(Category category);

    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    ResourceResponse toResponse(Resource resource);

    @Mapping(target = "categoryName", source = "category.name")
    ResourceSummary toSummary(Resource resource);

    /** Prepisuje polja iz zahteva u postojeći entitet. Kategoriju i status postavlja servis. */
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "active", ignore = true)
    void updateEntity(ResourceRequest request, @MappingTarget Resource resource);
}
