package br.com.sigafm.dto.usuario;

import br.com.sigafm.model.enums.EnumPerfil;

public record UsuarioResponse(Long id, String nomeUsuario, EnumPerfil perfil, boolean ativo) {
}
