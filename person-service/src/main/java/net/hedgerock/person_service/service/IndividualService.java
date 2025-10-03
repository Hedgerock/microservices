package net.hedgerock.person_service.service;

import net.hedgerock.person.dto.IndividualDto;
import net.hedgerock.person.dto.IndividualPageDto;
import net.hedgerock.person.dto.IndividualWriteDto;
import net.hedgerock.person.dto.IndividualWriteResponseDto;

import java.util.List;
import java.util.UUID;

public interface IndividualService {

    IndividualWriteResponseDto register(IndividualWriteDto writeDto);

    IndividualPageDto findByEmails(List<String> emails);

    IndividualDto findById(UUID id);

    void softDelete(UUID id);

    void hardDelete(UUID id);

    IndividualWriteResponseDto update(UUID id, IndividualWriteDto writeDto);

}
