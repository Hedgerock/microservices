package net.hedgerock.api.mapper;

import net.hedgerock.individual.dto.IndividualDto;
import net.hedgerock.individual.dto.IndividualWriteDto;
import net.hedgerock.individual.dto.IndividualWriteResponseDto;
import org.mapstruct.Mapper;

import static org.mapstruct.InjectionStrategy.CONSTRUCTOR;
import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING, injectionStrategy = CONSTRUCTOR)
public interface PersonMapper {

    net.hedgerock.person.dto.IndividualWriteDto from(IndividualWriteDto dto);
    net.hedgerock.person.dto.IndividualDto from (IndividualDto dto);

    IndividualDto from(net.hedgerock.person.dto.IndividualDto dto);
    IndividualWriteResponseDto from(net.hedgerock.person.dto.IndividualWriteResponseDto dto);
}
