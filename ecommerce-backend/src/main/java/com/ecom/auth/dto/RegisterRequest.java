package com.ecom.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class RegisterRequest {

	@NotBlank(message = "{name.validation}")
    private String name;

    @Email(message = "{email.validation}")
    @NotBlank(message = "{email.required.validation}")
    private String email;

    @NotBlank(message = "{password.validation}")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
        message = "{password.constraint}"
    )
    private String password;

    @NotBlank(message = "{role.req.validation}")
    @Pattern(
        regexp = "(?i)ADMIN|VENDOR|CUSTOMER",
        message = "{role.must.validation}"
    )
    private String role;

    private String shopName;
    private String gstNumber;
}
