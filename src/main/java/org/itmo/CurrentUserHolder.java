package org.itmo;

import org.itmo.entity.UserEntity;

import lombok.Setter;

public class CurrentUserHolder {
    @Setter
    private static UserEntity user;

    public static UserEntity getUser() {
        if (user == null) {
            throw new IllegalStateException("No current user");
        }
        return user;
    }
}
