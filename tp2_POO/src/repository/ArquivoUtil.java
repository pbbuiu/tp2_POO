package repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;


// Utilitário para resolver o diretório de dados e escapar/desescapar campos nos arquivos de persistência em texto (.txt).
 
public final class ArquivoUtil {

    private ArquivoUtil() {
    }

    
    // Resolve o diretório "dados" independentemente de o programa ser executado a partir da raiz do projeto (tp2_POO) ou do diretório pai.
     
    public static Path obterDiretorioDados() throws IOException {
        Path local = Paths.get("dados");
        Path subpasta = Paths.get("tp2_POO", "dados");

        Path escolhido;
        if (Files.isDirectory(local)) {
            escolhido = local;
        } else if (Files.isDirectory(subpasta)) {
            escolhido = subpasta;
        } else if (Files.isDirectory(Paths.get("tp2_POO"))) {
            escolhido = subpasta;
        } else {
            escolhido = local;
        }

        if (!Files.exists(escolhido)) {
            Files.createDirectories(escolhido);
        }
        return escolhido;
    }

    
    //Escapa caracteres especiais (\, ;, quebras de linha) para gravação segura em linha .txt.
     
    public static String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto
                .replace("\\", "\\\\")
                .replace(";", "\\;")
                .replace("\r", " ")
                .replace("\n", " ");
    }

    
    //Reverte o escape de um campo lido do arquivo .txt
     
    public static String desescapar(String texto) {
        if (texto == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        boolean escapando = false;
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (escapando) {
                sb.append(c);
                escapando = false;
            } else if (c == '\\') {
                escapando = true;
            } else {
                sb.append(c);
            }
        }
        if (escapando) {
            sb.append('\\');
        }
        return sb.toString();
    }

    
    //Divide uma linha por ';' respeitando separadores escapados (\;)
     
    public static String[] dividirCampos(String linha) {
        List<String> campos = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        boolean escapando = false;

        for (int i = 0; i < linha.length(); i++) {
            char c = linha.charAt(i);
            if (escapando) {
                atual.append('\\').append(c);
                escapando = false;
            } else if (c == '\\') {
                escapando = true;
            } else if (c == ';') {
                campos.add(desescapar(atual.toString()));
                atual.setLength(0);
            } else {
                atual.append(c);
            }
        }
        if (escapando) {
            atual.append('\\');
        }
        campos.add(desescapar(atual.toString()));
        return campos.toArray(new String[0]);
    }
}
