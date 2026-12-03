package repository;

import exception.PersistenciaException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Administrador;
import model.Cliente;
import model.Usuario;

// Repositório responsável pela persistência de usuários (administradores e clientes) em arquivo texto (dados/usuarios.txt).
public class UsuarioRepository {
    private static final String NOME_ARQUIVO = "usuarios.txt";

    // Mapa indexado pelo login em minúsculas para garantir unicidade e busca rápida
    private final Map<String, Usuario> usuarios;

    public UsuarioRepository() {
        this.usuarios = new LinkedHashMap<>();
    }

    public Path getCaminhoArquivo() throws IOException {
        return ArquivoUtil.obterDiretorioDados().resolve(NOME_ARQUIVO);
    }

    public boolean arquivoExiste() {
        try {
            return Files.exists(getCaminhoArquivo());
        } catch (IOException e) {
            return false;
        }
    }

    // Carrega os usuários a partir do arquivo dados/usuarios.txt.
    public void carregar() throws PersistenciaException {
        this.usuarios.clear();
        try {
            Path arquivo = getCaminhoArquivo();
            if (!Files.exists(arquivo)) {
                return;
            }

            try (BufferedReader br = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
                String linha;
                while ((linha = br.readLine()) != null) {
                    linha = linha.trim();
                    if (linha.isEmpty() || linha.startsWith("#")) {
                        continue;
                    }
                    String[] campos = ArquivoUtil.dividirCampos(linha);
                    if (campos.length < 4) {
                        continue;
                    }
                    String tipo = campos[0];
                    String nome = campos[1];
                    String login = campos[2];
                    String senha = campos[3];

                    Usuario usuario;
                    if ("ADMIN".equalsIgnoreCase(tipo)) {
                        usuario = new Administrador(nome, login, senha);
                    } else {
                        usuario = new Cliente(nome, login, senha);
                    }
                    this.usuarios.put(usuario.getLogin().toLowerCase(), usuario);
                }
            }
        } catch (IOException | IllegalArgumentException e) {
            throw new PersistenciaException("Erro ao carregar usuários do arquivo: " + e.getMessage(), e);
        }
    }

    // Salva todos os usuários cadastrados em dados/usuarios.txt.
    public void salvar() throws PersistenciaException {
        try {
            Path arquivo = getCaminhoArquivo();
            try (BufferedWriter bw = Files.newBufferedWriter(arquivo, StandardCharsets.UTF_8)) {
                bw.write("# TIPO;NOME;LOGIN;SENHA");
                bw.newLine();
                for (Usuario u : this.usuarios.values()) {
                    String tipo = (u instanceof Administrador) ? "ADMIN" : "CLIENTE";
                    bw.write(tipo + ";"
                            + ArquivoUtil.escapar(u.getNome()) + ";"
                            + ArquivoUtil.escapar(u.getLogin()) + ";"
                            + ArquivoUtil.escapar(u.getSenha()));
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao salvar usuários no arquivo: " + e.getMessage(), e);
        }
    }

    public void adicionar(Usuario usuario) throws PersistenciaException {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuário não pode ser nulo.");
        }
        this.usuarios.put(usuario.getLogin().toLowerCase(), usuario);
        salvar();
    }

    public Usuario buscarPorLogin(String login) {
        if (login == null) {
            return null;
        }
        return this.usuarios.get(login.trim().toLowerCase());
    }

    public boolean existeLogin(String login) {
        return buscarPorLogin(login) != null;
    }

    public List<Usuario> listarTodos() {
        return new ArrayList<>(this.usuarios.values());
    }

    // Retorna apenas os usuários do perfil Cliente (uso de downcasting).
    public List<Cliente> listarClientes() {
        List<Cliente> clientes = new ArrayList<>();
        for (Usuario u : this.usuarios.values()) {
            if (u instanceof Cliente) {
                clientes.add((Cliente) u);
            }
        }
        return clientes;
    }

    public boolean estaVazio() {
        return this.usuarios.isEmpty();
    }
}
