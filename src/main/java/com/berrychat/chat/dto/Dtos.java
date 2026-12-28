package com.berrychat.chat.dto;

import jakarta.validation.constraints.*;

public final class Dtos {
    public record Register(
        @NotBlank @Pattern(regexp = "[A-Za-z0-9_]{3,30}", message = "Username: 3-30 letters, numbers or _") String username,
        @NotBlank @Email @Size(max = 120) String email,
        @NotNull @Size(min = 8, max = 72, message = "Password: 8-72 characters") String password) {}
    public record Login(@NotBlank String email, @NotBlank String password) {}
    public record Profile(Long id, String username, String email, int avatar, String mood) {}
    public record Update(
        @NotBlank @Pattern(regexp = "[A-Za-z0-9_]{3,30}", message = "Username: 3-30 letters, numbers or _") String username,
        @NotBlank @Email @Size(max = 120) String email,
        @NotBlank @Size(max = 40) String mood,
        @Min(0) @Max(15) int avatar) {}
    public record Password(@NotBlank String current,
        @NotNull @Size(min = 8, max = 72, message = "New password: 8-72 characters") String next) {}
    public record Auth(String token, Profile user) {}
}
