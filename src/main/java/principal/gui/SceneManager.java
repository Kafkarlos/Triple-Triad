package principal.gui;

import java.util.HashMap;
import java.util.Map;

import javafx.scene.Scene;
import javafx.stage.Stage;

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
