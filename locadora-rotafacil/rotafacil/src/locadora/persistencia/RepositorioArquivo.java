package locadora.persistencia;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import locadora.excecoes.PersistenciaException;
import locadora.modelo.Locadora;

/** Persistência por serialização Java em um único arquivo (dados/locadora.dat). */
public class RepositorioArquivo implements Repositorio {
    private final Path arquivo;

    public RepositorioArquivo() {
        this(Paths.get("dados", "locadora.dat"));
    }

    public RepositorioArquivo(Path arquivo) {
        this.arquivo = arquivo;
    }

    @Override
    public Locadora carregar() throws PersistenciaException {
        if (!Files.exists(arquivo)) {
            return new Locadora();
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(arquivo))) {
            return (Locadora) in.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            preservarCopia();
            throw new PersistenciaException("Não foi possível ler os dados salvos em " + arquivo
                    + ". O arquivo foi preservado com a extensão .bak e o sistema iniciará vazio.", e);
        }
    }

    @Override
    public void salvar(Locadora locadora) throws PersistenciaException {
        try {
            Path pasta = arquivo.toAbsolutePath().getParent();
            if (pasta != null) {
                Files.createDirectories(pasta);
            }
            Path temporario = Paths.get(arquivo.toString() + ".tmp");
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temporario))) {
                out.writeObject(locadora);
            }
            Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível gravar os dados em " + arquivo
                    + ". Verifique se a pasta tem permissão de escrita.", e);
        }
    }

    private void preservarCopia() {
        try {
            Files.copy(arquivo, Paths.get(arquivo.toString() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ignorado) {
            // melhor esforço: a cópia de segurança não pode impedir o sistema de abrir
        }
    }
}
