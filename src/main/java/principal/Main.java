package principal;

import javafx.application.Application;

import principal.console.Console;
import principal.gui.App;

/**
 * Ponto de entrada do projeto.
 *
 * Sem argumentos abre a interface gráfica (JavaFX). Para jogar no terminal,
 * execute passando o argumento "console".
 */
public class Main {

	public static void main(String[] args) {
		if (args.length > 0 && "console".equalsIgnoreCase(args[0])) {
			Console.beginConsole();
		} else {
			Application.launch(App.class, args);
		}
	}
}
