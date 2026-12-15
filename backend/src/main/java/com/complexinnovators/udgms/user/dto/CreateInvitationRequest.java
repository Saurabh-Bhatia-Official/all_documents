package com.complexinnovators.udgms.user.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
public record CreateInvitationRequest(@NotBlank @Email @Size(max=320) String email,
                                      @NotBlank @Size(max=80) @Pattern(regexp="[A-Za-z][A-Za-z0-9 _-]*") String role) {}
