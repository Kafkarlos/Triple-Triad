package principal.controller;

import java.util.List;

import principal.model.Card;
import principal.model.Player;
import principal.model.TripleTriad;
import principal.model.enums.Color;

public class Controlador {

	private TripleTriad game;

	public Controlador(Player player1, Player player2) {
		this.game = new TripleTriad(player1, player2);
	}

	public void startGame() {
		game.createRandomCards();
		game.dealTheCards();
	}

	public boolean playCard(int row, int col, int turn) {
		return game.playCard(row, col, turn);
	}
	
	public Player getPlayerOfTurn(int turn) {
	    return game.getPlayerOfTurn(turn);
	}

	public String gameScenario(int turn) {
		return game.gameScenario(turn);
	}

	public boolean checkPosition(int row, int col) {
		return game.checkPosition(row, col);
	}

	public Color verifyMatchResult() {
		return game.verifyMatchResult();
	}

	public void suddenDeath() {
		game.suddenDeath();
	}
	public int[] gameScore() {
		return game.gameScore();
	}
	
	public String showBoard() {
		return game.showBoard();
	}
	
	public Card getCard(int row, int col) {
		return game.getCard(row, col);
	}
	
	public List<Card> getHandOfTurn(int turn) {
		return game.getHandOfTurn(turn);
	}
}