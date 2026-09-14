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
    
    @NotBlank(message = "{validation.not.blank}")
    @Size(min = 2, max = 100, message = "{validation.size.min}")
    @Pattern(regexp = "^[a-zA-Zа-яА-ЯіІїЇєЄ\\s]+$", message = "{validation.name.letters}")
    private String name;
    
    @NotBlank(message = "{validation.not.blank}")
    @Pattern(regexp = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$", message = "{validation.email.invalid}")
    private String email;
    
    @NotBlank(message = "{validation.not.blank}")
    @Size(min = 8, message = "{validation.password.invalid}")
    @Pattern(regexp = ".*[A-Za-zА-Яа-яІіЇїЄє].*", message = "{validation.password.letter}")
    private String password;
    
    @Size(max = 19, message = "{validation.size.max}")
    @Pattern(regexp = "^$|^[0-9]{13,19}$", message = "{validation.card.length}")
    private String card;
}
