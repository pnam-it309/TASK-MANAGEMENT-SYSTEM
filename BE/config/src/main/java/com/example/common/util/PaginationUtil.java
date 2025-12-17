package com.example.common.util;

import com.example.common.dto.ApiResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

public class PaginationUtil {

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 20;
    private static final int MAX_SIZE = 100;

    private PaginationUtil() {
        // Utility class
    }

    public static Pageable createPageRequest(Integer page, Integer size) {
        return createPageRequest(page, size, Sort.unsorted());
    }

    public static Pageable createPageRequest(Integer page, Integer size, Sort sort) {
        if (page == null || page < 0) {
            page = DEFAULT_PAGE;
        }
        
        if (size == null || size <= 0) {
            size = DEFAULT_SIZE;
        } else if (size > MAX_SIZE) {
            size = MAX_SIZE;
        }
        
        return PageRequest.of(page, size, sort);
    }

    public static <T, R> ApiResponse.PageResponse<R> toPageResponse(Page<T> page, Function<T, R> converter) {
        List<R> content = page.getContent().stream()
                .map(converter)
                .collect(Collectors.toList());

        return new ApiResponse.PageResponse<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    public static <T> ApiResponse.PageResponse<T> toPageResponse(Page<T> page) {
        return new ApiResponse.PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    public static <T> ApiResponse<ApiResponse.PageResponse<T>> createPagedResponse(Page<T> page) {
        return ApiResponse.paginated(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements()
        );
    }
}
