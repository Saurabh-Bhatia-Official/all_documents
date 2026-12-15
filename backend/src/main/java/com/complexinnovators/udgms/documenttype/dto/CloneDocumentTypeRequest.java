package com.complexinnovators.udgms.documenttype.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
public record CloneDocumentTypeRequest(@NotBlank @Size(max=60) @Pattern(regexp="[A-Za-z0-9_-]+") String code,
                                       @NotBlank @Size(max=200) String name) {}
