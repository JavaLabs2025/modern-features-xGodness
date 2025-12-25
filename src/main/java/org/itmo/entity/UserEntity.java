package org.itmo.entity;

import lombok.Getter;

@Getter
public final class UserEntity extends AbstractEntity {
    private final String username;

    public UserEntity(String username) {
        super();
        this.username = username;
    }
}
