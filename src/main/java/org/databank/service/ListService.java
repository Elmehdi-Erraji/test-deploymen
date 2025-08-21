package org.databank.service;

import org.databank.dto.*;
import org.springframework.stereotype.Service;

@Service
public interface ListService {

    /**
     * Get all lists for a user
     */
    PagedResponse<ListDto> getUserLists(String userEmail, int page, int size);

    /**
     * Get list by ID (check ownership or sharing)
     */
    ListDto getListById(Long listId, String userEmail);

    /**
     * Create new list
     */
    ListDto createList(ListRequest listRequest, String userEmail);

    /**
     * Update existing list
     */
    ListDto updateList(Long listId, ListRequest listRequest, String userEmail);

    /**
     * Delete list
     */
    void deleteList(Long listId, String userEmail);

    /**
     * Add items to list
     */
    void addItemsToList(Long listId, AddToListRequest addRequest, String userEmail);

    /**
     * Remove item from list
     */
    void removeItemFromList(Long listId, Long itemId, String userEmail);

    /**
     * Get list items with pagination
     */
    PagedResponse<ListItemDto> getListItems(Long listId, String userEmail, int page, int size);

    /**
     * Export list data
     */
    ExportResponse exportList(Long listId, String format, String userEmail);

    /**
     * Check if user can access list
     */
    boolean canAccessList(Long listId, String userEmail);

    /**
     * Share list with other users
     */
    void shareList(Long listId, String userEmail, boolean shared);

    /**
     * Get shared lists
     */
    PagedResponse<ListDto> getSharedLists(int page, int size);
}