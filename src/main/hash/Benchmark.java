package hash;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class Benchmark {
    // nomes do arquivo e quantidade de buscas
    private static final int MAX_NOMES = 5000;
    private static final int BUSCAS_PRESENTES = 1000;
    private static final int BUSCAS_AUSENTES  = 1000;

    public static void main(String[] args) throws Exception {
        String path = (args.length > 0) ? args[0] : "female_names.txt";
        String[] nomes = carregarNomes(path);

        // roda os testes para as duas funções hash
        ensaio(new HashTableJavaHash(32), nomes);
        ensaio(new HashTableDJB2(32), nomes);
    }

    private static void ensaio(AbstractHashTable tabela, String[] nomes) throws IOException {
        // insere os nomes na tabela
        for (int i = 0; i < nomes.length; i++) {
            if (nomes[i] != null) tabela.insert(nomes[i]);
        }

        // mede o tempo das buscas
        int np = Math.min(BUSCAS_PRESENTES, contarNaoNulos(nomes));
        for (int i = 0; i < np; i++) tabela.contains(nomes[i]);
        for (int i = 0; i < BUSCAS_AUSENTES; i++) tabela.contains("__ABSENT__" + i);

        // mostra os resultados principais no console
        System.out.println("Função: " + tabela.name());
        System.out.println("Colisões: " + tabela.collisions());
        System.out.printf("Tempo inserção: %.3f ms\n", tabela.insertTimeMillis());
        System.out.printf("Tempo busca: %.3f ms\n", tabela.searchTimeMillis());

        // salva a distribuição completa em arquivo
        salvarDistribuicao(tabela);

        // imprimir a distribuição
        int[] sizes = tabela.bucketSizes();
        System.out.println("Distribuição (índice -> quantidade):");
        for (int i = 0; i < sizes.length; i++) {
            System.out.println("[" + i + "] -> " + sizes[i]);
        }
        System.out.println("---------------------------------------------\n");
    }

    private static String[] carregarNomes(String path) throws IOException {
        String[] arr = new String[MAX_NOMES];
        int i = 0;
        BufferedReader br = new BufferedReader(
            new InputStreamReader(new FileInputStream(path), StandardCharsets.UTF_8)
        );
        String line;
        while ((line = br.readLine()) != null && i < arr.length) {
            line = line.trim();
            if (line.length() > 0) arr[i++] = line;
        }
        br.close();
        return arr;
    }

    private static int contarNaoNulos(String[] a) {
        int c = 0;
        for (int i = 0; i < a.length; i++) {
            if (a[i] != null) c++;
        }
        return c;
    }

    private static void salvarDistribuicao(AbstractHashTable t) throws IOException {
        int[] sizes = t.bucketSizes();
        String fileName = "distribuicao_" + sanitizar(t.name()) + ".txt";
        BufferedWriter bw = new BufferedWriter(
            new OutputStreamWriter(new FileOutputStream(fileName), StandardCharsets.UTF_8)
        );
        for (int i = 0; i < sizes.length; i++) {
            bw.write("[" + i + "] -> " + sizes[i]);
            bw.newLine();
        }
        bw.flush();
        bw.close();
    }

    private static String sanitizar(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9');
            sb.append(ok ? c : '_');
        }
        return sb.toString();
    }
}
