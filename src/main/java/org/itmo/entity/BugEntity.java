package org.itmo.entity;

import org.itmo.dto.BugDto;
import org.itmo.type.BugStatusEnum;

import lombok.Getter;
import lombok.Setter;

public final class BugEntity extends AbstractEntity {
    private final String title;
    @Getter
    @Setter
    private BugStatusEnum status;

    public BugEntity(String title) {
        super();
        this.title = title;
        this.status = BugStatusEnum.NEW;
    }

    public BugDto toDto() {
        return new BugDto(getId(), title, status);
    }
}
