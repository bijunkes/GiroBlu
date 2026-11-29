package model;

import java.io.*;

/**
 * Grava e lê o Sistema inteiro em um arquivo, fazendo com que os dados não se percam ao fechar o programa.
 */
public class Persistencia {

    /** Pasta onde o arquivo fica, ao lado de onde o programa é executado. */
    private static final File PASTA = new File("dados-gb26");
    /** Arquivo com os dados: dados-gb26/sistema.bin. */
    private static final File ARQUIVO = new File(PASTA, "sistema.bin");

    /**
     * Salva tudo do Sistema no arquivo e substitui o que tinha.
     *
     * @param sistema Sistema que vai ser salvo
     * @throws RegraDeNegocioException se não for possível gravar o arquivo
     */
    public static void salvar(Sistema sistema) {
        // Cria a pasta se ela ainda não existir
        PASTA.mkdirs();
        // try-with-resources fecha os arquivos sozinho no final
        try (FileOutputStream fos = new FileOutputStream(ARQUIVO); ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            // Serialização: transforma o objeto e todos os objetos ligados a ele em bytes
            oos.writeObject(sistema);
        } catch (IOException e) {
            throw new RegraDeNegocioException("Não foi possível salvar os dados: " + e.getMessage());
        }
    }

    /**
     * Lê o Sistema salvo. Se for a primeira execução e não houver arquivo,
     * retorna um Sistema vazio.
     *
     * @return Sistema com os dados salvos
     * @throws RegraDeNegocioException se não for possível ler o arquivo
     */
    public static Sistema carregar() {
        if (!ARQUIVO.exists()) {
            return new Sistema();
        }
        try (FileInputStream fis = new FileInputStream(ARQUIVO); ObjectInputStream ois = new ObjectInputStream(fis)) {
            // Operação inversa da serialização: reconstrói os objetos a partir dos bytes
            return (Sistema) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RegraDeNegocioException("Não foi possível carregar os dados: " + e.getMessage());
        }
    }

}
