package com.belongi.api.common.security;

public record AuthenticatedUser(Long id, boolean isAdmin) {
}
