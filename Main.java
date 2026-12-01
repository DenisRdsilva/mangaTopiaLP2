import java.util.Scanner;

import models.enums.PerfilUsuario;
import models.usuario.Usuario;
import repository.BancoDadosMemoria;
import repository.SeederDados;
import repository.dados.PedidoRepository;
import repository.dados.UsuarioRepository;
import repository.dados.catalogo.CatalogoRepository;
import repository.dados.leitura.ProgressoLeituraRepository;
import service.LojaVirtualService;
import service.PromocaoCupomService;
import service.autenticacao.AutenticacaoService;
import service.catalogo.CatalogoService;
import service.leitura.LeituraService;
import view.ViewLogin;
import view.admin.ViewGestaoCupons;
import view.admin.ViewMenuAdmin;
import view.leitor.ViewAssinaturaLeitor;
import view.leitor.ViewLojaCarrinho;
import view.leitor.ViewMenuLeitor;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // 1. Banco em Memória, Repositórios e Carga Inicial
        BancoDadosMemoria bancoMemoria = new BancoDadosMemoria();
        UsuarioRepository usuarioRepo = new UsuarioRepository(bancoMemoria);
        PedidoRepository pedidoRepo = new PedidoRepository();
        CatalogoRepository catalogoRepo = new CatalogoRepository(bancoMemoria);
        repository.dados.catalogo.CatalogoRepository catalogoDigitalRepo = new repository.dados.catalogo.CatalogoRepository(
                bancoMemoria);

        // 2. Serviços
        AutenticacaoService authService = new AutenticacaoService(usuarioRepo);
        LojaVirtualService lojaService = new LojaVirtualService(pedidoRepo, catalogoRepo);
        CatalogoService catalogoDigitalService = new CatalogoService(catalogoDigitalRepo);

        SeederDados.popularSeVazio(bancoMemoria, usuarioRepo, catalogoDigitalService, catalogoRepo);

        // 3. Views
       // 3. Views
        ViewLogin viewLogin = new ViewLogin(scanner, authService);
        PromocaoCupomService cupomService = new PromocaoCupomService(bancoMemoria);
        ViewGestaoCupons viewGestaoCupons = new ViewGestaoCupons(scanner, cupomService);

        ViewMenuAdmin viewMenuAdmin = new ViewMenuAdmin(
                scanner,
                authService,
                catalogoDigitalService,
                lojaService,
                viewGestaoCupons, // <-- Passe aqui!
                viewLogin);

        ViewLojaCarrinho viewLojaLeitor = new ViewLojaCarrinho(scanner, lojaService, bancoMemoria);
        ViewAssinaturaLeitor viewAssinatura = new ViewAssinaturaLeitor(scanner, bancoMemoria);

        ProgressoLeituraRepository progressoRepo = new ProgressoLeituraRepository();
        LeituraService leituraService = new LeituraService(progressoRepo);

        ViewMenuLeitor viewMenuLeitor = new ViewMenuLeitor(
                scanner,
                authService,
                catalogoDigitalService,
                leituraService,
                viewAssinatura,
                viewLojaLeitor,
                viewLogin);

        // 4. Loop Principal do Sistema
        boolean executando = true;
        while (executando) {
            Usuario logado = viewLogin.exibirTelaAcesso();

            if (logado == null) {
                executando = false;
                continue;
            }

            if (logado.getPerfil() == PerfilUsuario.ADMINISTRADOR) {
                viewMenuAdmin.exibirMenu();
            } else {
                viewMenuLeitor.exibirMenu();
            }
        }

        scanner.close();
        System.out.println("Sistema MangaTopia encerrado.");
    }
}