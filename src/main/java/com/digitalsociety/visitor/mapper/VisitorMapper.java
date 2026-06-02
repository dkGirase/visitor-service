package com.digitalsociety.visitor.mapper;

import com.digitalsociety.visitor.dto.response.VisitorResponse;
import com.digitalsociety.visitor.entity.Visitor;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface VisitorMapper {

    VisitorResponse toResponse(Visitor visitor);

    List<VisitorResponse> toResponseList(List<Visitor> visitors);
}