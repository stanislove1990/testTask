package taskTest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

@Data
public class UserRequest {
    @NotBlank(message = "FIO is mandatory")
    private String fio;

    @NotBlank(message = "Phone number is mandatory")
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Invalid phone number format")
    private String phoneNumber;

    @URL(message = "Invalid URL format for avatar")
    private String avatar;

    @NotBlank(message = "Role is mandatory")
    private String roleName;
}
