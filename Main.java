import java.util.Scanner;

import repository.dados.CatalogoRepository;
import repository.dados.PedidoRepository;
import service.LojaVirtualService;
import view.leitor.ViewLojaCarrinho;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        CatalogoRepository catalogoRepo = new CatalogoRepository();
        PedidoRepository pedidoRepo = new PedidoRepository();
        LojaVirtualService lojaService = new LojaVirtualService(pedidoRepo, catalogoRepo);

        ViewLojaCarrinho viewLoja = new ViewLojaCarrinho(scanner, lojaService);
        viewLoja.exibirMenuLoja("USR-001");

        scanner.close();
        System.out.println("Sistema encerrado.");
    }
}