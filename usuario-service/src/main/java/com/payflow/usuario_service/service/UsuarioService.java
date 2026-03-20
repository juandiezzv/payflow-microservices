package com.payflow.usuario_service.service;

import com.payflow.usuario_service.model.Usuario;
import com.payflow.usuario_service.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UsuarioService
{
    private final UsuarioRepository usuarioRepository;

    public List<Usuario> listarTodos()
    {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> buscarPorId(Long id)
    {
        return usuarioRepository.findById(id);
    }

    public Optional<Usuario> buscarPorEmail(String email)
    {
        return usuarioRepository.findByEmail(email);
    }

    public Usuario crear(Usuario usuario)
    {
        if(usuarioRepository.existsByEmail(usuario.getEmail()))
        {
            throw  new RuntimeException(("Ya existe un usuario con ese email"));
        }
        return usuarioRepository.save(usuario);
    }

    public void eliminar(Long id)
    {
        usuarioRepository.deleteById(id);
    }
}
