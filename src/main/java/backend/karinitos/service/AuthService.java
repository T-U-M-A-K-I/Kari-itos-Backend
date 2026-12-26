
package backend.karinitos.service;

import backend.karinitos.dto.usuarios.*;

public interface AuthService {

    LoginResponseDTO iniciarSesion(LoginRequestDTO dto);
}