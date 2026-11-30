package br.com.sigafm.dto.usuario;

import br.com.sigafm.model.enums.EnumPerfil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
        @NotBlank @Size(min = 3, max = 60) String nomeUsuario,
        @NotBlank @Size(min = 8, max = 100) String senha,
        @NotNull EnumPerfil perfil,
        Boolean ativo
) {
}
