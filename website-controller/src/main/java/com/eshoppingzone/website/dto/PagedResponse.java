package com.eshoppingzone.website.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Data
@Getter
@Setter
@Builder
public class PagedResponse<T> {

    @Builder.Default
    private List<T> content = new ArrayList<>();
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;
    private boolean hasNext;
    private boolean hasPrevious;
    private long startItem;
    private long endItem;

    public PagedResponse() {}

    public PagedResponse(List<T> content, int page, int size, long totalElements, int totalPages, boolean first, boolean last, boolean hasNext, boolean hasPrevious, long startItem, long endItem) {
        this.content = content != null ? content : new ArrayList<>();
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
        this.first = first;
        this.last = last;
        this.hasNext = hasNext;
        this.hasPrevious = hasPrevious;
        this.startItem = startItem;
        this.endItem = endItem;
    }

    public List<T> getContent() { return content != null ? content : new ArrayList<>(); }
    public void setContent(List<T> content) { this.content = content; }

    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }

    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }

    public long getTotalElements() { return totalElements; }
    public void setTotalElements(long totalElements) { this.totalElements = totalElements; }

    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }

    public boolean isFirst() { return first; }
    public void setFirst(boolean first) { this.first = first; }

    public boolean isLast() { return last; }
    public void setLast(boolean last) { this.last = last; }

    public boolean isHasNext() { return hasNext; }
    public void setHasNext(boolean hasNext) { this.hasNext = hasNext; }

    public boolean isHasPrevious() { return hasPrevious; }
    public void setHasPrevious(boolean hasPrevious) { this.hasPrevious = hasPrevious; }

    public long getStartItem() { return startItem; }
    public void setStartItem(long startItem) { this.startItem = startItem; }

    public long getEndItem() { return endItem; }
    public void setEndItem(long endItem) { this.endItem = endItem; }

    public static <T> PagedResponseBuilder<T> builder() {
        return new PagedResponseBuilder<T>();
    }

    public static class PagedResponseBuilder<T> {
        private List<T> content = new ArrayList<>();
        private int page;
        private int size;
        private long totalElements;
        private int totalPages;
        private boolean first;
        private boolean last;
        private boolean hasNext;
        private boolean hasPrevious;
        private long startItem;
        private long endItem;

        public PagedResponseBuilder<T> content(List<T> content) { this.content = content; return this; }
        public PagedResponseBuilder<T> page(int page) { this.page = page; return this; }
        public PagedResponseBuilder<T> size(int size) { this.size = size; return this; }
        public PagedResponseBuilder<T> totalElements(long totalElements) { this.totalElements = totalElements; return this; }
        public PagedResponseBuilder<T> totalPages(int totalPages) { this.totalPages = totalPages; return this; }
        public PagedResponseBuilder<T> first(boolean first) { this.first = first; return this; }
        public PagedResponseBuilder<T> last(boolean last) { this.last = last; return this; }
        public PagedResponseBuilder<T> hasNext(boolean hasNext) { this.hasNext = hasNext; return this; }
        public PagedResponseBuilder<T> hasPrevious(boolean hasPrevious) { this.hasPrevious = hasPrevious; return this; }
        public PagedResponseBuilder<T> startItem(long startItem) { this.startItem = startItem; return this; }
        public PagedResponseBuilder<T> endItem(long endItem) { this.endItem = endItem; return this; }

        public PagedResponse<T> build() {
            return new PagedResponse<T>(content, page, size, totalElements, totalPages, first, last, hasNext, hasPrevious, startItem, endItem);
        }
    }

    public static <T> PagedResponse<T> of(List<T> allItems, int page, int size) {
        if (allItems == null) {
            allItems = Collections.emptyList();
        }
        if (page < 1) {
            page = 1;
        }
        if (size < 1) {
            size = 10;
        }

        int totalElements = allItems.size();
        int totalPages = (int) Math.ceil((double) totalElements / (double) size);
        if (totalPages == 0) {
            totalPages = 1;
        }

        if (page > totalPages) {
            page = totalPages;
        }

        int fromIndex = (page - 1) * size;
        int toIndex = Math.min(fromIndex + size, totalElements);

        List<T> pageContent;
        if (fromIndex >= totalElements) {
            pageContent = Collections.emptyList();
        } else {
            pageContent = allItems.subList(fromIndex, toIndex);
        }

        long startItem = totalElements == 0 ? 0 : fromIndex + 1;
        long endItem = toIndex;

        return PagedResponse.<T>builder()
                .content(pageContent)
                .page(page)
                .size(size)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .first(page == 1)
                .last(page == totalPages)
                .hasNext(page < totalPages)
                .hasPrevious(page > 1)
                .startItem(startItem)
                .endItem(endItem)
                .build();
    }
}
