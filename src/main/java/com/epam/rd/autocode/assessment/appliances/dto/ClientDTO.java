package com.epam.rd.autocode.assessment.appliances.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClientDTO {
    private Long id;
    
    @NotBlank(message = "validation.not.blank")
    @Size(min = 2, max = 100, message = "validation.size.min")
    private String name;
    
    @NotBlank(message = "validation.not.blank")
    @Email(message = "validation.email.invalid")
    private String email;
    
    @NotBlank(message = "validation.not.blank")
    @Size(min = 6, message = "validation.password.invalid")
    private String password;
    
    @Size(max = 19, message = "validation.size.max")
    private String card;
}
