package principal.gui;

import java.net.URL;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Cena do menu principal: título, botão JOGAR (vai para a cena do jogo),
 * botão SAIR e uma prévia de algumas cartas.
 */
public class MenuView {

	private final SceneManager cenas;
	private final GameView jogo;
	private final Scene cena;

	public MenuView(SceneManager cenas, GameView jogo) {
		this.cenas = cenas;
		this.jogo = jogo;
		this.cena = criarCena();
	}

	private Scene criarCena() {
		Label titulo = new Label("TRIPLE TRIAD");
		titulo.getStyleClass().add("titulo");

		Label subtitulo = new Label("O clássico jogo de cartas de Final Fantasy");
		subtitulo.getStyleClass().add("subtitulo");

		HBox cartas = new HBox(14,
				miniatura("/Images/001.png"),
				miniatura("/Images/019.png"),
				miniatura("/Images/038.png"),
				miniatura("/Images/054.png"),
				miniatura("/Images/084.png"));
		cartas.setAlignment(Pos.CENTER);
		cartas.getStyleClass().add("baralho-menu");

		Button jogar = new Button("JOGAR");
		jogar.setId("botaoJogar");
		jogar.setFocusTraversable(false);
		jogar.getStyleClass().add("botao-principal");
		jogar.setOnAction(evento -> {
			jogo.novaPartida();
			cenas.trocarPara(SceneManager.JOGO);
		});

		Button sair = new Button("SAIR");
		sair.setId("botaoSair");
		sair.setFocusTraversable(false);
		sair.getStyleClass().add("botao-secundario");
		sair.setOnAction(evento -> Platform.exit());

		Label dica = new Label("Clique em JOGAR para começar uma partida  •  ESC para fechar o jogo");
		dica.getStyleClass().add("dica");

		VBox conteudo = new VBox(26, titulo, subtitulo, cartas, jogar, sair, dica);
		conteudo.setAlignment(Pos.CENTER);

		StackPane raiz = new StackPane(conteudo);
		raiz.getStyleClass().add("tela-menu");

		Scene cena = new Scene(raiz, App.LARGURA, App.ALTURA);
		aplicarEstilo(cena);
		bloquearTeclasDeFoco(cena);
		cena.setOnKeyPressed(evento -> {
			if (evento.getCode() == KeyCode.ESCAPE) {
				Platform.exit();
			}
		});
		return cena;
	}

	private ImageView miniatura(String caminho) {
		URL url = getClass().getResource(caminho);
		ImageView imagem = new ImageView(url == null ? null : new Image(url.toExternalForm()));
		imagem.setFitWidth(110);
		imagem.setFitHeight(110);
		imagem.setPreserveRatio(true);
		imagem.setSmooth(true);
		imagem.getStyleClass().add("miniatura");
		return imagem;
	}

	private void bloquearTeclasDeFoco(Scene cena) {
		cena.addEventFilter(KeyEvent.KEY_PRESSED, evento -> {
			if (evento.getCode() == KeyCode.ENTER || evento.getCode() == KeyCode.TAB) {
				evento.consume();
			}
		});
	}

	private void aplicarEstilo(Scene cena) {
		URL css = getClass().getResource("/Style/style.css");
		if (css != null) {
			cena.getStylesheets().add(css.toExternalForm());
		}
	}

	public Scene getCena() {
		return cena;
	}
}
