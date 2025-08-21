package org.databank.mapper;

import org.databank.dto.ListDto;
import org.databank.dto.ListItemDto;
import org.databank.entity.List;
import org.databank.entity.ListItem;
import org.springframework.stereotype.Component;

@Component
public class ListMapper {

    private final PersonMapper personMapper;
    private final CompanyMapper companyMapper;

    public ListMapper(PersonMapper personMapper, CompanyMapper companyMapper) {
        this.personMapper = personMapper;
        this.companyMapper = companyMapper;
    }

    public ListDto toDto(List list) {
        if (list == null) return null;

        return ListDto.builder()
                .id(list.getId())
                .name(list.getName())
                .description(list.getDescription())
                .userId(list.getUser().getId())
                .userEmail(list.getUser().getEmail())
                .isShared(list.getIsShared())
                .createdAt(list.getCreatedAt())
                .updatedAt(list.getUpdatedAt())
                .itemCount((long) list.getItemCount())
                .build();
    }

    public ListItemDto toItemDto(ListItem listItem) {
        if (listItem == null) return null;

        return ListItemDto.builder()
                .id(listItem.getId())
                .listId(listItem.getList().getId())
                .person(listItem.getPerson() != null ? personMapper.toDto(listItem.getPerson()) : null)
                .company(listItem.getCompany() != null ? companyMapper.toDto(listItem.getCompany()) : null)
                .addedAt(listItem.getAddedAt())
                .addedByUserEmail(listItem.getAddedByUser() != null ? listItem.getAddedByUser().getEmail() : null)
                .build();
    }
}