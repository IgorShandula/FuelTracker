// java
package com.example.fueltracker.dto;

import lombok.*;
import jakarta.validation.constraints.*;
import lombok.experimental.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class SignupRequest extends UserRequest {
//    @NotBlank
    private String captchaToken;
}
