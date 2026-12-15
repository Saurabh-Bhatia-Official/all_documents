package com.complexinnovators.udgms.template.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
public record DuplicateTemplateRequest(@NotBlank @Size(max=200) String name,
                                      @Pattern(regexp="ORG|WORKSPACE|PERSONAL") String scope) {}
