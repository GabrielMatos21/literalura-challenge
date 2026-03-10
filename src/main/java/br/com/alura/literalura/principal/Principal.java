package br.com.alura.literalura.principal;

import br.com.alura.literalura.model.Autor;
import br.com.alura.literalura.model.DadosBusca;
import br.com.alura.literalura.model.DadosLivro;
import br.com.alura.literalura.model.Livro;
import br.com.alura.literalura.repository.AutorRepository;
import br.com.alura.literalura.repository.LivroRepository;
import br.com.alura.literalura.service.ConsumoApi;
import br.com.alura.literalura.service.ConverteDados;

import java.util.List;
import java.util.Scanner;

public class Principal {
    private Scanner leitura = new Scanner(System.in);
    private ConsumoApi consumo = new ConsumoApi();
    private ConverteDados conversor = new ConverteDados();
    private final String ENDERECO = "https://gutendex.com/books/?search=";
    private LivroRepository livroRepositorio;
    private AutorRepository autorRepositorio;

    public Principal(LivroRepository livroRepositorio, AutorRepository autorRepositorio) {
        this.livroRepositorio = livroRepositorio;
        this.autorRepositorio = autorRepositorio;
    }

    public void exibeMenu() {
        var opcao = -1;
        while (opcao != 0) {
            var menu = """
                    \n=== LITER ALURA ===
                    1 - Buscar livro pelo título
                    2 - Listar livros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos em um determinado ano
                    5 - Listar livros por idioma
                    0 - Sair
                    \nEscolha uma opção:
                    """;
            System.out.println(menu);
            opcao = leitura.nextInt();
            leitura.nextLine();

            switch (opcao) {
                case 1 -> buscarLivroWeb();
                case 2 -> listarLivrosRegistrados();
                case 3 -> listarAutoresRegistrados();
                case 4 -> listarAutoresVivos();
                case 5 -> listarLivrosPorIdioma();
                case 0 -> System.out.println("Saindo...");
                default -> System.out.println("Opção inválida!");
            }
        }
    }

    private void buscarLivroWeb() {
        System.out.println("Digite o nome do livro para busca:");
        var tituloBusca = leitura.nextLine();
        var json = consumo.obterDados(ENDERECO + tituloBusca.replace(" ", "+"));
        var dadosBusca = conversor.obterDados(json, DadosBusca.class);

        if (dadosBusca.resultados().isEmpty()) {
            System.out.println("Livro não encontrado na API.");
        } else {
            DadosLivro dadosLivro = dadosBusca.resultados().get(0);
            Livro livro = new Livro(dadosLivro);
            Autor autor = new Autor(dadosLivro.autores().get(0));

            autorRepositorio.save(autor);
            livro.setAutor(autor);
            livroRepositorio.save(livro);

            System.out.println("\nLivro salvo com sucesso no banco de dados!");
            System.out.println(livro.toString());
        }
    }

    private void listarLivrosRegistrados() {
        System.out.println("\n--- LIVROS REGISTRADOS NO BANCO ---");
        List<Livro> livros = livroRepositorio.findAll();
        livros.forEach(System.out::println);
    }

    private void listarAutoresRegistrados() {
        System.out.println("\n--- AUTORES REGISTRADOS NO BANCO ---");
        List<Autor> autores = autorRepositorio.findAll();
        autores.forEach(System.out::println);
    }

    private void listarAutoresVivos() {
        System.out.println("Digite o ano que deseja pesquisar:");
        var ano = leitura.nextInt();
        // Aqui buscamos quem nasceu antes ou igual ao ano e morreu depois ou igual ao ano
        List<Autor> autores = autorRepositorio.findByAnoNascimentoLessThanEqualAndAnoFalecimentoGreaterThanEqual(ano, ano);

        if (autores.isEmpty()) {
            System.out.println("Nenhum autor encontrado vivo nesse período.");
        } else {
            autores.forEach(System.out::println);
        }
    }

    private void listarLivrosPorIdioma() {
        System.out.println("Digite o idioma (ex: pt, en, fr):");
        var idioma = leitura.nextLine();
        List<Livro> livros = livroRepositorio.findByIdioma(idioma);
        livros.forEach(System.out::println);
    }
}