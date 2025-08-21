package org.databank.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.databank.dto.*;
import org.databank.entity.Company;
import org.databank.entity.List;
import org.databank.entity.ListItem;
import org.databank.entity.Person;
import org.databank.entity.User;
import org.databank.exception.ResourceNotFoundException;
import org.databank.mapper.ListMapper;
import org.databank.repository.*;
import org.databank.service.ExportService;
import org.databank.service.ListService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ListServiceImpl implements ListService {

    private final ListRepository listRepository;
    private final ListItemRepository listItemRepository;
    private final UserRepository userRepository;
    private final PersonRepository personRepository;
    private final CompanyRepository companyRepository;
    private final ListMapper listMapper;
    private final ExportService exportService;

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ListDto> getUserLists(String userEmail, int page, int size) {
        log.info("Getting lists for user: {}", userEmail);

        Pageable pageable = PageRequest.of(page, size);
        Page<List> listPage = listRepository.findByUserEmail(userEmail, pageable);

        java.util.List<ListDto> listDtos = listPage.getContent().stream()
                .map(listMapper::toDto)
                .collect(java.util.stream.Collectors.toList());

        return PagedResponse.<ListDto>builder()
                .content(listDtos)
                .page(listPage.getNumber())
                .size(listPage.getSize())
                .totalElements(listPage.getTotalElements())
                .totalPages(listPage.getTotalPages())
                .first(listPage.isFirst())
                .last(listPage.isLast())
                .empty(listPage.isEmpty())
                .numberOfElements(listPage.getNumberOfElements())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ListDto getListById(Long listId, String userEmail) {
        log.info("Getting list by ID: {} for user: {}", listId, userEmail);

        List list = listRepository.findByIdAndAccessibleByUser(listId, userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("List", "id", listId));

        return listMapper.toDto(list);
    }

    @Override
    @Transactional
    public ListDto createList(ListRequest listRequest, String userEmail) {
        log.info("Creating list for user: {}", userEmail);

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));

        List list = List.builder()
                .name(listRequest.getName())
                .description(listRequest.getDescription())
                .user(user)
                .isShared(listRequest.getIsShared())
                .build();

        list = listRepository.save(list);

        log.info("List created successfully with ID: {}", list.getId());
        return listMapper.toDto(list);
    }

    @Override
    @Transactional
    public ListDto updateList(Long listId, ListRequest listRequest, String userEmail) {
        log.info("Updating list: {} for user: {}", listId, userEmail);

        List list = listRepository.findByIdAndUserEmail(listId, userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("List", "id", listId));

        list.setName(listRequest.getName());
        list.setDescription(listRequest.getDescription());
        list.setIsShared(listRequest.getIsShared());

        list = listRepository.save(list);

        log.info("List updated successfully: {}", listId);
        return listMapper.toDto(list);
    }

    @Override
    @Transactional
    public void deleteList(Long listId, String userEmail) {
        log.info("Deleting list: {} for user: {}", listId, userEmail);

        List list = listRepository.findByIdAndUserEmail(listId, userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("List", "id", listId));

        listRepository.delete(list);
        log.info("List deleted successfully: {}", listId);
    }

    @Override
    @Transactional
    public void addItemsToList(Long listId, AddToListRequest addRequest, String userEmail) {
        log.info("Adding items to list: {} for user: {}", listId, userEmail);

        if (addRequest.isEmpty()) {
            throw new IllegalArgumentException("Add request must contain either person IDs or company IDs");
        }

        // Find the list and verify ownership
        List list = listRepository.findByIdAndUserEmail(listId, userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("List", "id", listId));

        // Get the user
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));

        int addedCount = 0;

        // Add people to list
        if (addRequest.hasPersonIds()) {
            log.info("Adding {} people to list {}", addRequest.getPersonIds().size(), listId);

            for (Long personId : addRequest.getPersonIds()) {
                try {
                    // Check if person exists
                    Person person = personRepository.findById(personId)
                            .orElseThrow(() -> new ResourceNotFoundException("Person", "id", personId));

                    // Check if person is already in the list
                    boolean alreadyExists = listItemRepository.existsByListIdAndPersonId(listId, personId);

                    if (!alreadyExists) {
                        ListItem listItem = ListItem.builder()
                                .list(list)
                                .person(person)
                                .addedByUser(user)
                                .build();

                        listItemRepository.save(listItem);
                        addedCount++;
                        log.info("Added person {} to list {}", personId, listId);
                    } else {
                        log.info("Person {} already exists in list {}, skipping", personId, listId);
                    }
                } catch (Exception e) {
                    log.error("Failed to add person {} to list {}: {}", personId, listId, e.getMessage());
                    // Continue with other items instead of failing completely
                }
            }
        }

        // Add companies to list
        if (addRequest.hasCompanyIds()) {
            log.info("Adding {} companies to list {}", addRequest.getCompanyIds().size(), listId);

            for (Long companyId : addRequest.getCompanyIds()) {
                try {
                    // Check if company exists
                    Company company = companyRepository.findById(companyId)
                            .orElseThrow(() -> new ResourceNotFoundException("Company", "id", companyId));

                    // Check if company is already in the list
                    boolean alreadyExists = listItemRepository.existsByListIdAndCompanyId(listId, companyId);

                    if (!alreadyExists) {
                        ListItem listItem = ListItem.builder()
                                .list(list)
                                .company(company)
                                .addedByUser(user)
                                .build();

                        listItemRepository.save(listItem);
                        addedCount++;
                        log.info("Added company {} to list {}", companyId, listId);
                    } else {
                        log.info("Company {} already exists in list {}, skipping", companyId, listId);
                    }
                } catch (Exception e) {
                    log.error("Failed to add company {} to list {}: {}", companyId, listId, e.getMessage());
                    // Continue with other items instead of failing completely
                }
            }
        }

        log.info("Successfully added {} items to list {}", addedCount, listId);
    }

    @Override
    @Transactional
    public void removeItemFromList(Long listId, Long itemId, String userEmail) {
        log.info("Removing item: {} from list: {} for user: {}", itemId, listId, userEmail);

        // Check if user can access the list
        if (!canAccessList(listId, userEmail)) {
            throw new AccessDeniedException("Access denied to list");
        }

        ListItem listItem = listItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("ListItem", "id", itemId));

        if (!listItem.getList().getId().equals(listId)) {
            throw new IllegalArgumentException("Item does not belong to the specified list");
        }

        listItemRepository.delete(listItem);
        log.info("Item removed from list successfully: {}", itemId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ListItemDto> getListItems(Long listId, String userEmail, int page, int size) {
        log.info("Getting items for list: {} for user: {}", listId, userEmail);

        if (!canAccessList(listId, userEmail)) {
            throw new AccessDeniedException("Access denied to list");
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<ListItem> itemPage = listItemRepository.findByListId(listId, pageable);

        java.util.List<ListItemDto> itemDtos = itemPage.getContent().stream()
                .map(listMapper::toItemDto)
                .collect(java.util.stream.Collectors.toList());

        return PagedResponse.<ListItemDto>builder()
                .content(itemDtos)
                .page(itemPage.getNumber())
                .size(itemPage.getSize())
                .totalElements(itemPage.getTotalElements())
                .totalPages(itemPage.getTotalPages())
                .first(itemPage.isFirst())
                .last(itemPage.isLast())
                .empty(itemPage.isEmpty())
                .numberOfElements(itemPage.getNumberOfElements())
                .build();
    }

    @Override
    @Transactional
    public ExportResponse exportList(Long listId, String format, String userEmail) {
        log.info("Exporting list: {} in format: {} for user: {}", listId, format, userEmail);

        if (!canAccessList(listId, userEmail)) {
            throw new AccessDeniedException("Access denied to list");
        }

        // Get person IDs from the list
        java.util.List<Long> personIds = listItemRepository.findPersonIdsByListId(listId);

        if (personIds.isEmpty()) {
            throw new IllegalArgumentException("List contains no people to export");
        }

        ExportRequest exportRequest = ExportRequest.builder()
                .personIds(personIds)
                .format(format)
                .fileName("list_" + listId + "_export")
                .build();

        if ("CSV".equalsIgnoreCase(format)) {
            return exportService.exportToCsv(exportRequest, userEmail);
        } else if ("EXCEL".equalsIgnoreCase(format)) {
            return exportService.exportToExcel(exportRequest, userEmail);
        } else {
            throw new IllegalArgumentException("Unsupported export format: " + format);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canAccessList(Long listId, String userEmail) {
        return listRepository.canUserAccessList(listId, userEmail);
    }

    @Override
    @Transactional
    public void shareList(Long listId, String userEmail, boolean shared) {
        log.info("Setting list sharing: {} to {} for user: {}", listId, shared, userEmail);

        List list = listRepository.findByIdAndUserEmail(listId, userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("List", "id", listId));

        list.setIsShared(shared);
        listRepository.save(list);

        log.info("List sharing updated successfully: {}", listId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ListDto> getSharedLists(int page, int size) {
        log.info("Getting shared lists");

        Pageable pageable = PageRequest.of(page, size);
        Page<List> listPage = listRepository.findSharedLists(pageable);

        java.util.List<ListDto> listDtos = listPage.getContent().stream()
                .map(listMapper::toDto)
                .collect(java.util.stream.Collectors.toList());

        return PagedResponse.<ListDto>builder()
                .content(listDtos)
                .page(listPage.getNumber())
                .size(listPage.getSize())
                .totalElements(listPage.getTotalElements())
                .totalPages(listPage.getTotalPages())
                .first(listPage.isFirst())
                .last(listPage.isLast())
                .empty(listPage.isEmpty())
                .numberOfElements(listPage.getNumberOfElements())
                .build();
    }
}