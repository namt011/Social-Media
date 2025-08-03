package com.example.Web_Social.Component;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;

public abstract class PageImplMixin<T> {
    @JsonCreator
    public PageImplMixin(
            @JsonProperty("content") List<T> content,
            @JsonProperty("number") int number,
            @JsonProperty("size") int size,
            @JsonProperty("totalElements") long totalElements,
            @JsonProperty("pageable") PageRequest pageable,
            @JsonProperty("last") boolean last,
            @JsonProperty("totalPages") int totalPages,
            @JsonProperty("sort") Sort sort,
            @JsonProperty("first") boolean first,
            @JsonProperty("numberOfElements") int numberOfElements
    ) {
        // Constructor mẫu để Jackson có thể deserialize
    }

    // Thêm các annotation @JsonProperty cho tất cả các trường cần thiết
    @JsonProperty("content") abstract List<T> getContent();
    @JsonProperty("totalElements") abstract long getTotalElements();
    @JsonProperty("number") abstract int getNumber();
    @JsonProperty("size") abstract int getSize();
    @JsonProperty("pageable") abstract PageRequest getPageable();
    // ... Thêm các trường khác nếu cần
}
