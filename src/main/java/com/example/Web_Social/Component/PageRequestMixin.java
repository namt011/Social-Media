package com.example.Web_Social.Component;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

public abstract class PageRequestMixin {
    @JsonCreator
    public PageRequestMixin(
            @JsonProperty("pageNumber") int page,
            @JsonProperty("pageSize") int size,
            @JsonProperty("sort") Sort sort) {
    }
}
