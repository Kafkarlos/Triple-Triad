package principal.gui;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import principal.controller.Controlador;
import principal.model.Card;
import principal.model.Player;
import principal.model.enums.Color;

/**
 * Cena da partida: tabuleiro 3x3 clicável, mão do jogador da vez, placar e
 * botões para voltar ao menu ou começar outra partida.
 *
 * A cada clique em uma casa vazia a primeira carta da mão do jogador da vez é
 * jogada (regra "Order" do Triple Triad) e o turno passa para o adversário.
 */
public class GameView {

	private static final int LINHAS = 3;
	private static final int COLUNAS = 3;
	private static final int TOTAL_DE_JOGADAS = LINHAS * COLUNAS;
	private static final double TAMANHO_CASA = 200;
	private static final double TAMANHO_CARTA_DA_MAO = 140;

	private final SceneManager cenas;
	private final Scene cena;

	private final GridPane tabuleiro = new GridPane();
	private final HBox maoDoJogador = new HBox(18);
	private final VBox maoVisivelOponente = new VBox(10);
	private final Label rotuloTurno = new Label();
	private final HBox rotuloPlacar = new HBox(12);
	private final Label rotuloPrefixoPlacar = new Label("PONTOS:");
	private final Label rotuloPontosVermelho = new Label();
	private final Label rotuloSeparadorPlacar = new Label("|");
	private final Label rotuloPontosAzul = new Label();
	private final Label rotuloMensagem = new Label();
	private final Label rotuloDica = new Label();

	private StackPane overlayMorteSubita;

	private static final String DICA_DA_MAO = "A primeira carta da mão (destacada em dourado) é a que será jogada na casa escolhida.";
	private static final String DICA_DE_FIM = "Clique em NOVA PARTIDA para jogar outra vez ou em VOLTAR AO MENU.";

	private Controlador controlador;
	private int turno;
	private boolean partidaEncerrada;

	public GameView(SceneManager cenas) {
		this.cenas = cenas;
		this.cena = criarCena();
		novaPartida();
	}

	private Scene criarCena() {
		BorderPane raiz = new BorderPane();
		raiz.getStyleClass().add("tela-jogo");
		raiz.setTop(criarCabecalho());
		raiz.setCenter(criarCentro());
		raiz.setBottom(criarRodape());

		overlayMorteSubita = criarOverlayMorteSubita();
		StackPane camada = new StackPane(raiz, overlayMorteSubita);

		Scene cena = new Scene(camada, App.LARGURA, App.ALTURA);
		URL css = getClass().getResource("/Style/style.css");
		if (css != null) {
			cena.getStylesheets().add(css.toExternalForm());
		}
		cena.addEventFilter(KeyEvent.KEY_PRESSED, evento -> {
			if (evento.getCode() == KeyCode.ENTER || evento.getCode() == KeyCode.TAB) {
				evento.consume();
			}
		});
		cena.setOnKeyPressed(evento -> {
			if (evento.getCode() == KeyCode.ESCAPE) {
				cenas.trocarPara(SceneManager.MENU);
			}
		});
		return cena;
	}

	private StackPane criarCabecalho() {
		Label titulo = new Label("TRIPLE TRIAD");
		titulo.getStyleClass().add("titulo-pequeno");

		rotuloTurno.getStyleClass().add("rotulo-turno");

		rotuloPlacar.setAlignment(Pos.CENTER);
		rotuloPlacar.getStyleClass().add("rotulo-placar");
		rotuloPrefixoPlacar.getStyleClass().add("placar-prefixo");
		rotuloPontosVermelho.getStyleClass().add("placar-vermelho");
		rotuloSeparadorPlacar.getStyleClass().add("placar-separador");
		rotuloPontosAzul.getStyleClass().add("placar-azul");
		rotuloPlacar.getChildren().setAll(rotuloPrefixoPlacar, rotuloPontosVermelho,
				rotuloSeparadorPlacar, rotuloPontosAzul);

		Button novaPartida = new Button("NOVA PARTIDA");
		novaPartida.setId("botaoNovaPartida");
		novaPartida.setFocusTraversable(false);
		novaPartida.getStyleClass().add("botao-secundario");
		novaPartida.setOnAction(evento -> novaPartida());

		Button voltar = new Button("VOLTAR AO MENU");
		voltar.setId("botaoVoltarMenu");
		voltar.setFocusTraversable(false);
		voltar.getStyleClass().add("botao-secundario");
		voltar.setOnAction(evento -> cenas.trocarPara(SceneManager.MENU));

		VBox centroCabecalho = new VBox(4, rotuloTurno, rotuloPlacar);
		centroCabecalho.setAlignment(Pos.CENTER);

		HBox acoes = new HBox(12, novaPartida, voltar);
		acoes.setAlignment(Pos.CENTER_RIGHT);

		StackPane cabecalho = new StackPane(titulo, centroCabecalho, acoes);
		StackPane.setAlignment(titulo, Pos.CENTER_LEFT);
		StackPane.setAlignment(centroCabecalho, Pos.CENTER);
		StackPane.setAlignment(acoes, Pos.CENTER_RIGHT);
		cabecalho.setPadding(new Insets(12, 32, 12, 32));
		cabecalho.getStyleClass().add("cabecalho");
		return cabecalho;
	}

	private VBox criarCentro() {
		tabuleiro.setHgap(16);
		tabuleiro.setVgap(16);
		tabuleiro.setAlignment(Pos.CENTER);

		rotuloMensagem.getStyleClass().add("mensagem");
		rotuloMensagem.setText("");
		
		maoVisivelOponente.setAlignment(Pos.CENTER);
	    maoVisivelOponente.setMinWidth(170);
	    
	    HBox areaTabuleiro = new HBox(32, tabuleiro, maoVisivelOponente);
	    areaTabuleiro.setAlignment(Pos.CENTER);

		VBox centro = new VBox(10, rotuloMensagem, areaTabuleiro);
		centro.setAlignment(Pos.CENTER);
		centro.setPadding(new Insets(8, 24, 8, 24));
		return centro;
	}

	private VBox criarRodape() {
		Label tituloMao = new Label("SUA MÃO");
		tituloMao.getStyleClass().add("titulo-secundario");

		rotuloDica.setText(DICA_DA_MAO);
		rotuloDica.getStyleClass().add("dica");

		maoDoJogador.setAlignment(Pos.CENTER);
		maoDoJogador.setMinHeight(TAMANHO_CARTA_DA_MAO + 12);

		VBox rodape = new VBox(6, tituloMao, maoDoJogador, rotuloDica);
		rodape.setAlignment(Pos.CENTER);
		rodape.setPadding(new Insets(6, 32, 16, 32));
		return rodape;
	}

	private StackPane criarOverlayMorteSubita() {
		Label titulo = new Label("MORTE SUBITA");
		titulo.getStyleClass().add("overlay-titulo");

		Label pergunta = new Label("Deseja continuar?");
		pergunta.getStyleClass().add("overlay-pergunta");

		Button continuar = new Button("CONTINUAR");
		continuar.setId("botaoContinuarMorteSubita");
		continuar.setFocusTraversable(false);
		continuar.getStyleClass().add("botao-continuar");
		continuar.setOnAction(evento -> continuarAposMorteSubita());

		VBox painel = new VBox(14, titulo, pergunta, continuar);
		painel.setAlignment(Pos.CENTER);
		painel.getStyleClass().add("overlay-painel");
		VBox.setMargin(continuar, new Insets(12, 0, 0, 0));

		StackPane overlay = new StackPane(painel);
		overlay.getStyleClass().add("overlay-fundo");
		overlay.setPickOnBounds(true);
		overlay.setVisible(false);
		return overlay;
	}

	private void mostrarOverlayMorteSubita() {
		overlayMorteSubita.setVisible(true);
	}

	private void esconderOverlayMorteSubita() {
		overlayMorteSubita.setVisible(false);
	}

	private void continuarAposMorteSubita() {
		if (!overlayMorteSubita.isVisible()) {
			return;
		}
		esconderOverlayMorteSubita();

		int[] placar = controlador.gameScore();
		controlador.suddenDeath();
		turno = 0;
		partidaEncerrada = false;
		rotuloMensagem.setText("Empate por " + placar[0] + " x " + placar[1]
				+ "! Morte súbita iniciada com as cartas da cor de cada jogador.");
		rotuloDica.setText(DICA_DA_MAO);
		atualizarTela();
	}

	/** Inicia uma partida nova do zero (sorteia cartas e limpa o tabuleiro). */
	public void novaPartida() {
		controlador = new Controlador(new Player(Color.RED), new Player(Color.BLUE));
		controlador.startGame();
		turno = 0;
		partidaEncerrada = false;
		esconderOverlayMorteSubita();
		rotuloMensagem.setText("");
		rotuloDica.setText(DICA_DA_MAO);
		atualizarTela();
	}

	private void jogar(int linha, int coluna) {
		if (partidaEncerrada) {
			return;
		}
		if (!controlador.playCard(linha, coluna, turno)) {
			rotuloMensagem.setText("Essa casa já está ocupada. Escolha outra.");
			return;
		}

		rotuloMensagem.setText("");
		turno++;
		atualizarTela();

		if (turno >= TOTAL_DE_JOGADAS) {
			encerrarPartida();
		}
	}

	private void atualizarTela() {
		desenharTabuleiro();
		desenharMaoVisivelOponente();
		desenharMaoDoJogador();

		Color corDaVez = corDoTurno();
		rotuloTurno.setText("VEZ DE " + nomeDoJogador(corDaVez));
		rotuloTurno.getStyleClass().removeAll("turno-vermelho", "turno-azul", "turno-fim");
		rotuloTurno.getStyleClass().add(corDaVez == Color.RED ? "turno-vermelho" : "turno-azul");

		int[] placar = controlador.gameScore();
		rotuloPontosVermelho.setText("VERMELHO " + placar[0]);
		rotuloPontosAzul.setText("AZUL " + placar[1]);
	}
	
	private void desenharMaoVisivelOponente() {
		maoVisivelOponente.getChildren().clear();
		if (partidaEncerrada) {
			return;
		}

		List<Card> maoOponente = controlador.getHandOfTurn(turno + 1);

		Label titulo = new Label("OPONENTE");
		titulo.getStyleClass().add("titulo-secundario");

		Label subtitulo = new Label("Cartas visíveis");
		subtitulo.getStyleClass().add("dica");

		maoVisivelOponente.getChildren().addAll(titulo, subtitulo);

		List<Card> visiveis = new ArrayList<Card>();
		for (Card carta : maoOponente) {
			if (carta.isVisible()) {
				visiveis.add(carta);
			}
		}

		if (visiveis.isEmpty()) {
			Label semVisiveis = new Label("Nenhuma");
			semVisiveis.getStyleClass().add("dica");
			maoVisivelOponente.getChildren().add(semVisiveis);
			return;
		}

		for (Card carta : visiveis) {
			int posicao = maoOponente.indexOf(carta) + 1;

			Label rotuloPosicao = new Label("Posição na mão: " + posicao + "°");
			rotuloPosicao.getStyleClass().add("dica");

			CardView visao = CardView.criar(carta, 110);
			visao.getStyleClass().add("carta-pequena");

			VBox itemCarta = new VBox(2, rotuloPosicao, visao);
			itemCarta.setAlignment(Pos.CENTER);

			maoVisivelOponente.getChildren().add(itemCarta);
		}
	}

	private void desenharTabuleiro() {
		tabuleiro.getChildren().clear();
		for (int linha = 0; linha < LINHAS; linha++) {
			for (int coluna = 0; coluna < COLUNAS; coluna++) {
				tabuleiro.add(criarCasa(linha, coluna), coluna, linha);
			}
		}
	}
	

	private StackPane criarCasa(final int linha, final int coluna) {
		Card carta = controlador.getCard(linha, coluna);

		StackPane casa = new StackPane();
		casa.setId("casa-" + linha + "-" + coluna);
		casa.getStyleClass().add("casa");
		casa.setPrefSize(TAMANHO_CASA, TAMANHO_CASA);
		casa.setMinSize(TAMANHO_CASA, TAMANHO_CASA);
		casa.setMaxSize(TAMANHO_CASA, TAMANHO_CASA);

		if (carta != null) {
			casa.getChildren().add(CardView.criar(carta, TAMANHO_CASA - 12));
		} else {
			Label vazio = new Label(String.valueOf(linha * COLUNAS + coluna + 1));
			vazio.getStyleClass().add("casa-vazia");
			casa.getChildren().add(vazio);
			casa.getStyleClass().add("casa-livre");
			if (!partidaEncerrada) {
				casa.setOnMouseClicked(evento -> jogar(linha, coluna));
			}
		}
		return casa;
	}

	private void desenharMaoDoJogador() {
		maoDoJogador.getChildren().clear();
		if (partidaEncerrada) {
			return;
		}

		List<Card> cartas = controlador.getHandOfTurn(turno);
		for (int i = 0; i < cartas.size(); i++) {
			CardView visao = CardView.criar(cartas.get(i), TAMANHO_CARTA_DA_MAO);
			visao.getStyleClass().add("carta-pequena");
			if (i == 0) {
				visao.getStyleClass().add("carta-proxima");
			}
			maoDoJogador.getChildren().add(visao);
		}
	}

	private void encerrarPartida() {
		Color vencedor = controlador.verifyMatchResult();
		int[] placar = controlador.gameScore();

		if (vencedor == Color.GRAY) {
			mostrarOverlayMorteSubita();
			return;
		}

		partidaEncerrada = true;

		rotuloMensagem.setText("Fim de jogo! " + nomeDoJogador(vencedor) + " venceu por "
				+ placar[0] + " x " + placar[1] + ".");

		rotuloTurno.setText("PARTIDA ENCERRADA");
		rotuloTurno.getStyleClass().removeAll("turno-vermelho", "turno-azul", "turno-fim");
		rotuloTurno.getStyleClass().add("turno-fim");

		desenharTabuleiro();
		maoDoJogador.getChildren().clear();
		rotuloDica.setText(DICA_DE_FIM);
	}

	private Color corDoTurno() {
		return (turno % 2 == 0) ? Color.RED : Color.BLUE;
	}

	private String nomeDoJogador(Color cor) {
		return cor == Color.RED ? "JOGADOR 1 (VERMELHO)" : "JOGADOR 2 (AZUL)";
	}

	public Scene getCena() {
		return cena;
	}
}
