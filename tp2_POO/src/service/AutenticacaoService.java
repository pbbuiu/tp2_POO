package service;

import exception.AutenticacaoException;
import exception.PersistenciaException;
import java.util.List;
import model.Cliente;
import model.Usuario;
import repository.UsuarioRepository;

// Serviço responsável pela autenticação de usuários e cadastro de novos clientes.
public class AutenticacaoService {
    private final UsuarioRepository usuarioRepository;

    public AutenticacaoService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    // Realiza o login validando credenciais e retornando o usuário autenticado.
    public Usuario login(String login, String senha) throws AutenticacaoException {
        if (login == null || login.trim().isEmpty() || senha == null || senha.isEmpty()) {
            throw new AutenticacaoException("Informe login e senha para entrar.");
        }

        Usuario usuario = usuarioRepository.buscarPorLogin(login.trim());
        if (usuario == null || !usuario.autenticar(login.trim(), senha)) {
            throw new AutenticacaoException("Login ou senha inválidos.");
        }
        return usuario;
    }

    // Cadastra um novo cliente no sistema e persiste em arquivo .txt.
    public Cliente cadastrarCliente(String nome, String login, String senha)
            throws AutenticacaoException, PersistenciaException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new AutenticacaoException("O nome do cliente é obrigatório.");
        }
        if (login == null || login.trim().isEmpty()) {
            throw new AutenticacaoException("O login é obrigatório.");
        }
        if (login.trim().contains(" ")) {
            throw new AutenticacaoException("O login não pode conter espaços.");
        }
        if (senha == null || senha.length() < 4) {
            throw new AutenticacaoException("A senha deve ter pelo menos 4 caracteres.");
        }
        if (usuarioRepository.existeLogin(login.trim())) {
            throw new AutenticacaoException("Já existe um usuário cadastrado com o login '" + login.trim() + "'.");
        }

        Cliente novoCliente = new Cliente(nome.trim(), login.trim(), senha);
        usuarioRepository.adicionar(novoCliente);
        return novoCliente;
    }

    public List<Cliente> listarClientes() {
        return usuarioRepository.listarClientes();
    }

    public List<Usuario> listarUsuarios() {
        return usuarioRepository.listarTodos();
    }
}
