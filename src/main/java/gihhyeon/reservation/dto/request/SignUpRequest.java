package gihhyeon.reservation.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SignUpRequest {

    @NotBlank(message = "로그인 ID는 필수입니다.")
    @Size(min = 3, max = 50, message = "로그인 ID는 3자 이상 50자 이하여야 합니다.")
    private String loginId;

    @NotBlank(message = "비밀번호는 필수입니다.")
    @Size(min = 4, max = 255, message = "비밀번호는 4자 이상이어야 합니다.")
    private String password;

    @NotBlank(message = "이름은 필수입니다.")
    @Size(max = 10, message = "이름은 10자 이하여야 합니다.")
    private String name;

    @Size(max = 20, message = "학번은 20자 이하여야 합니다.")
    private String studentNum;
}

