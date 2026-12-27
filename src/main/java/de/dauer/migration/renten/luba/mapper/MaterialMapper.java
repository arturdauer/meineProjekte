package de.dauer.migration.renten.luba.mapper;

import de.dauer.migration.generated.model.Material;
import de.dauer.migration.renten.luba.domain.MaterialEntity;
import org.mapstruct.Mapper;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Mapper(componentModel = "spring")
public interface MaterialMapper {

    Material toDto(MaterialEntity entity);

    MaterialEntity toEntity(Material dto);

    default OffsetDateTime map(LocalDateTime value) {
        return value == null
                ? null
                : value.atOffset(ZoneOffset.UTC);
    }

    default LocalDateTime map(OffsetDateTime value) {
        return value == null
                ? null
                : value.toLocalDateTime();
    }
}
