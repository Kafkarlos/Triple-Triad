package principal.gui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Ponto de entrada da interface gráfica do Triple Triad.
 *
 * Cria o Stage principal (1440x1024) e as duas cenas do jogo: o menu e a
 * partida. A troca entre elas é feita pelo {@link SceneManager}.
 */
public class App extends Application {

	public static final double LARGURA = 1440;
	public static final double ALTURA = 1024;

	@Override
	public void start(Stage stage) {
		SceneManager cenas = new SceneManager(stage);

		GameView jogo = new GameView(cenas);
		MenuView menu = new MenuView(cenas, jogo);

		Scene cenaMenu = menu.getCena();
		Scene cenaJogo = jogo.getCena();

		cenas.registrar(SceneManager.MENU, cenaMenu);
		cenas.registrar(SceneManager.JOGO, cenaJogo);

		stage.setTitle("Triple Triad");
		cenas.trocarPara(SceneManager.MENU);
		stage.show();

		// garante o tamanho exato da janela pedido (1440x1024)
		stage.setWidth(LARGURA);
		stage.setHeight(ALTURA);
		stage.setMinWidth(1024);
		stage.setMinHeight(768);
	}

	public static void main(String[] args) {
		launch(args);
	}
}
