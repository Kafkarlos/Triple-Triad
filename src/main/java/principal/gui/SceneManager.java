package principal.gui;

import java.util.HashMap;
import java.util.Map;

import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Responsável por guardar as cenas do jogo e trocá-las no Stage principal.
 *
 * As cenas são criadas uma única vez e reaproveitadas, então o estado da
 * partida (tabuleiro, mão dos jogadores, placar) continua intacto ao
 * alternar entre o menu e o jogo.
 */
public class SceneManager {

	public static final String MENU = "menu";
	public static final String JOGO = "jogo";

	private final Stage stage;
	private final Map<String, Scene> cenas = new HashMap<String, Scene>();

	public SceneManager(Stage stage) {
		this.stage = stage;
	}

	public void registrar(String nome, Scene cena) {
		cenas.put(nome, cena);
	}

	public void trocarPara(String nome) {
		Scene cena = cenas.get(nome);
		if (cena == null) {
			throw new IllegalArgumentException("Cena não registrada: " + nome);
		}
		stage.setScene(cena);
	}

	public Stage getStage() {
		return stage;
	}
}
