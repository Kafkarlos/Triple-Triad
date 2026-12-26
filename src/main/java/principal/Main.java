package principal;

import javafx.application.Application;

import principal.console.Console;
import principal.gui.App;

public class Main {

	public static void main(String[] args) {
		if (args.length > 0 && "console".equalsIgnoreCase(args[0])) {
			Console.beginConsole();
		} else {
			Application.launch(App.class, args);
		}
	}
}
