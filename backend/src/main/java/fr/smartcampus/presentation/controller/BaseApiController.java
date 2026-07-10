package fr.smartcampus.presentation.controller;

import fr.smartcampus.shared.exception.BadRequestException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

public abstract class BaseApiController {

    private static final int MAX_PAGE_SIZE = 100;

    private static final Set<String> DEFAULT_ALLOWED_SORT_FIELDS = Set.of(
            "id", "createdAt", "updatedAt", "name", "code", "label",
            "email", "firstName", "lastName", "status", "type",
            "startDate", "endDate", "date"
    );

    protected Pageable createPageable(int page, int size, String sortBy, String sortDir) {
        Set<String> allowedFields = getAllowedSortFields();
        if (!allowedFields.contains(sortBy)) {
            throw new BadRequestException("Invalid sort field: " + sortBy
                    + ". Allowed fields: " + allowedFields);
        }
        int cappedSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        return PageRequest.of(page, cappedSize, sort);
    }

    protected Set<String> getAllowedSortFields() {
        return DEFAULT_ALLOWED_SORT_FIELDS;
    }
}
