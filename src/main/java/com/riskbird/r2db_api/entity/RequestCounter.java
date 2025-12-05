package com.riskbird.r2db_api.entity;

import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;

@Table("REQUEST_COUNTER")
public class RequestCounter implements Persistable<String> {
    @Id
    private String id;
    private Long count;

    @Transient
    private transient boolean isNew = false;

    public RequestCounter(String id, Long count) {
        this.id = id;
        this.count = count;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }

    @Override
    public String toString() {
        return String.format("RequestCounter [id=%s, count=%s]", id, count);
    }

    @Override
    public @Nullable String getId() {
        return id;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }

    public RequestCounter setNew() {
        this.isNew = true;
        return this;
    }
}
