package com.flm.staff.dto;

import lombok.Builder;

@Builder
public record LoginResponse(String token, long expiresInMillis, String role, String staffId, boolean requirePasswordReset) {}
