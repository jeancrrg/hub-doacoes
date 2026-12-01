package com.hubdoacoes.campanha.domain.mapper;

import com.hubdoacoes.campanha.domain.dto.request.PublicarCampanhaRequest;
import com.hubdoacoes.campanha.domain.dto.response.CampanhaResponse;
import com.hubdoacoes.campanha.domain.dto.response.CampanhaResponse.ItemResponse;
import com.hubdoacoes.campanha.domain.entity.Campanha;
import com.hubdoacoes.campanha.domain.entity.ItemCampanha;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CampanhaMapper {

    @Mapping(target = "itens", ignore = true)
    Campanha toEntity(PublicarCampanhaRequest request);

    ItemResponse toResponse(ItemCampanha item);

    CampanhaResponse toResponse(Campanha campanha);
}
