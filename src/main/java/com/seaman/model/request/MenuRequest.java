package com.seaman.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
@Data
public class MenuRequest {
    @NotBlank
    private String username;
}
