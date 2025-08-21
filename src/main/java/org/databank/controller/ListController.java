package org.databank.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.databank.dto.*;
import org.databank.service.ListService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/lists")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class ListController {

    private final ListService listService;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<ListDto>>> getUserLists(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        PagedResponse<ListDto> lists = listService.getUserLists(authentication.getName(), page, size);
        return ResponseEntity.ok(ApiResponse.success(lists));
    }

    @GetMapping("/{listId}")
    public ResponseEntity<ApiResponse<ListDto>> getListById(
            @PathVariable Long listId,
            Authentication authentication) {

        ListDto list = listService.getListById(listId, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ListDto>> createList(
            @Valid @RequestBody ListRequest listRequest,
            Authentication authentication) {

        ListDto list = listService.createList(listRequest, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(list, "List created successfully"));
    }

    @PutMapping("/{listId}")
    public ResponseEntity<ApiResponse<ListDto>> updateList(
            @PathVariable Long listId,
            @Valid @RequestBody ListRequest listRequest,
            Authentication authentication) {

        ListDto list = listService.updateList(listId, listRequest, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(list, "List updated successfully"));
    }

    @DeleteMapping("/{listId}")
    public ResponseEntity<ApiResponse<Void>> deleteList(
            @PathVariable Long listId,
            Authentication authentication) {

        listService.deleteList(listId, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(null, "List deleted successfully"));
    }

    @PostMapping("/{listId}/items")
    public ResponseEntity<ApiResponse<Void>> addItemsToList(
            @PathVariable Long listId,
            @Valid @RequestBody AddToListRequest addRequest,
            Authentication authentication) {

        listService.addItemsToList(listId, addRequest, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(null, "Items added to list successfully"));
    }

    @DeleteMapping("/{listId}/items/{itemId}")
    public ResponseEntity<ApiResponse<Void>> removeItemFromList(
            @PathVariable Long listId,
            @PathVariable Long itemId,
            Authentication authentication) {

        listService.removeItemFromList(listId, itemId, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(null, "Item removed from list"));
    }

    @GetMapping("/{listId}/items")
    public ResponseEntity<ApiResponse<PagedResponse<ListItemDto>>> getListItems(
            @PathVariable Long listId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        PagedResponse<ListItemDto> items = listService.getListItems(listId, authentication.getName(), page, size);
        return ResponseEntity.ok(ApiResponse.success(items));
    }

    @PostMapping("/{listId}/export")
    public ResponseEntity<ApiResponse<ExportResponse>> exportList(
            @PathVariable Long listId,
            @RequestParam(defaultValue = "CSV") String format,
            Authentication authentication) {

        ExportResponse export = listService.exportList(listId, format, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(export, "List export initiated"));
    }

    @PutMapping("/{listId}/share")
    public ResponseEntity<ApiResponse<Void>> shareList(
            @PathVariable Long listId,
            @RequestParam boolean shared,
            Authentication authentication) {

        listService.shareList(listId, authentication.getName(), shared);
        return ResponseEntity.ok(ApiResponse.success(null, "List sharing updated"));
    }

    @GetMapping("/shared")
    public ResponseEntity<ApiResponse<PagedResponse<ListDto>>> getSharedLists(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PagedResponse<ListDto> lists = listService.getSharedLists(page, size);
        return ResponseEntity.ok(ApiResponse.success(lists));
    }

    @GetMapping("/{listId}/can-access")
    public ResponseEntity<ApiResponse<Boolean>> canAccessList(
            @PathVariable Long listId,
            Authentication authentication) {

        boolean canAccess = listService.canAccessList(listId, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(canAccess));
    }
}