package principal.gui;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

import principal.model.Card;
import principal.model.enums.Color;

/**
 * Componente visual de uma carta: usa a arte de /Images como fundo e desenha
 * os quatro valores (cima, esquerda, direita e baixo) e o nome por cima.
 *
 * A borda da carta indica o dono: vermelha (Jogador 1), azul (Jogador 2) ou
 * cinza quando a carta ainda não pertence a ninguém.
 */
public class CardView extends StackPane {

	private static final Map<Integer, Image> CACHE_DE_ARTES = new HashMap<Integer, Image>();

	private CardView(double tamanho) {
		setPrefSize(tamanho, tamanho);
		setMinSize(tamanho, tamanho);
		setMaxSize(tamanho, tamanho);
		getStyleClass().add("carta");
	}

	public static CardView criar(Card carta, double tamanho) {
		CardView visao = new CardView(tamanho);
		visao.getStyleClass().add(estiloDoDono(carta));

		Image arte = carregarArte(carta);
		if (arte != null) {
			ImageView imagem = new ImageView(arte);
			imagem.setFitWidth(tamanho - 10);
			imagem.setFitHeight(tamanho - 10);
			imagem.setPreserveRatio(true);
			imagem.setSmooth(true);
			visao.getChildren().add(imagem);
			visao.getChildren().add(nome(carta, tamanho));
		} else {
			Label semArte = new Label(carta.getName());
			semArte.getStyleClass().add("nome-carta");
			semArte.setWrapText(true);
			semArte.setAlignment(Pos.CENTER);
			visao.getChildren().add(semArte);
		}

		visao.getChildren().add(valor(carta.getRank("UP"), Pos.TOP_CENTER, new Insets(4, 0, 0, 0)));
		visao.getChildren().add(valor(carta.getRank("LEFT"), Pos.CENTER_LEFT, new Insets(0, 0, 0, 6)));
		visao.getChildren().add(valor(carta.getRank("RIGHT"), Pos.CENTER_RIGHT, new Insets(0, 6, 0, 0)));
		visao.getChildren().add(valor(carta.getRank("DOWN"), Pos.BOTTOM_RIGHT, new Insets(0, 8, 6, 0)));

		return visao;
	}

	private static Label valor(int numero, Pos alinhamento, Insets margem) {
		Label rotulo = new Label(textoDoValor(numero));
		rotulo.getStyleClass().add("valor-carta");
		rotulo.setAlignment(alinhamento);
		StackPane.setAlignment(rotulo, alinhamento);
		StackPane.setMargin(rotulo, margem);
		return rotulo;
	}

	private static Label nome(Card carta, double tamanho) {
		Label rotulo = new Label(carta.getName());
		rotulo.getStyleClass().add("nome-carta");
		rotulo.setMaxWidth(tamanho - 20);
		StackPane.setAlignment(rotulo, Pos.BOTTOM_LEFT);
		StackPane.setMargin(rotulo, new Insets(0, 0, 8, 8));
		return rotulo;
	}

	/** A letra A representa o valor 10, como no tabuleiro do jogo. */
	private static String textoDoValor(int numero) {
		return numero >= 10 ? "A" : String.valueOf(numero);
	}

	private static String estiloDoDono(Card carta) {
		if (carta.getOwner() == null) {
			return "carta-neutra";
		}
		return carta.getOwner().getColor() == Color.RED ? "carta-vermelha" : "carta-azul";
	}

	private static Image carregarArte(Card carta) {
		Integer id = Integer.valueOf(carta.getId());
		if (CACHE_DE_ARTES.containsKey(id)) {
			return CACHE_DE_ARTES.get(id);
		}

		URL url = CardView.class.getResource(String.format("/Images/%03d.png", id));
		Image arte = (url == null) ? null : new Image(url.toExternalForm());
		CACHE_DE_ARTES.put(id, arte);
		return arte;
	}
}
