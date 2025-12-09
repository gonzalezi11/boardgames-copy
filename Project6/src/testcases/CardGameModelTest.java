package testcases;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import BlackJack.CardGameModel;

import java.util.ArrayList;

class CardGameModelTest {

    private CardGameModel model;

    // Use a setup method to create a fresh model before each test
    @BeforeEach
    void setUp() {
        model = new CardGameModel();
    }

    // --- Deterministic Tests (Reliable without mocking) ---

    @Test
    void constructor_initializesDefaultState() {
        assertFalse(model.isGameOver(), "Game should start not over.");
        assertTrue(model.getWinner().isEmpty(), "Winner should be empty at start.");
        assertTrue(model.getPlayerCards().isEmpty(), "Player cards list should be empty.");
        assertTrue(model.getDealerCards().isEmpty(), "Dealer cards list should be empty.");
    }

    @Test
    void calculateTotal_sumsSimpleCards() {
        // We bypass the game logic and manually manipulate the card list for total testing
        ArrayList<Integer> cards = new ArrayList<>();
        cards.add(5);
        cards.add(7);
        // Call the getter which uses the private calculateTotal method
        model.getPlayerCards().addAll(cards);
        assertEquals(12, model.getPlayerValue(), "5 + 7 should equal 12.");
    }

    @Test
    void calculateTotal_aceCountsAs11ByDefault() {
        ArrayList<Integer> cards = new ArrayList<>();
        cards.add(1); // Ace
        cards.add(5);
        model.getPlayerCards().addAll(cards);
        assertEquals(16, model.getPlayerValue(), "Ace(11) + 5 should equal 16.");
    }

    @Test
    void calculateTotal_aceChangesTo1WhenTotalExceeds21() {
        ArrayList<Integer> cards = new ArrayList<>();
        cards.add(1);  // Ace (11)
        cards.add(10); // 10
        cards.add(5);  // Total would be 26. Ace changes to 1.
        model.getPlayerCards().addAll(cards);
        assertEquals(16, model.getPlayerValue(), "Ace should change to 1 to prevent bust (1 + 10 + 5).");
    }

    @Test
    void calculateTotal_multipleAcesChangeTo1AsNeeded() {
        ArrayList<Integer> cards = new ArrayList<>();
        cards.add(1);  // Ace 1
        cards.add(1);  // Ace 2
        cards.add(10); // 10
        cards.add(8);  // 8
        // Total starts: 11 + 11 + 10 + 8 = 40.
        // 1st Ace: 1 + 11 + 10 + 8 = 30.
        // 2nd Ace: 1 + 1 + 10 + 8 = 20.
        model.getPlayerCards().addAll(cards);
        assertEquals(20, model.getPlayerValue(), "Multiple aces should be converted to 1 as needed.");
    }

    // --- Non-Deterministic Tests (Rely on chance, verify possible outcomes) ---

    @Test
    void newGame_initialDealHasFourCards() {
        model.newGame();

        assertEquals(2, model.getPlayerCards().size(), "Player must get 2 cards.");
        assertEquals(2, model.getDealerCards().size(), "Dealer must get 2 cards.");
    }

    @Test
    void newGame_totalsAreWithinRange() {
        model.newGame();

        // The minimum possible total is 2 (1+1). The maximum is 21 (10+11 (Ace)).
        // Since we are not mocking, we just check the output is valid.
        int playerValue = model.getPlayerValue();
        int dealerValue = model.getDealerValue();

        assertTrue(playerValue >= 2 && playerValue <= 21, "Player total must be between 2 and 21.");
        assertTrue(dealerValue >= 2 && dealerValue <= 21, "Dealer total must be between 2 and 21.");
    }
    
    @Test
    void newGame_resetsState() {
        // Set game state to non-default
        model.getPlayerCards().add(10);
        model.getPlayerCards().add(10);
        
        // Assert pre-newGame state (2 cards)
        assertEquals(2, model.getPlayerCards().size());
        
        // ACT
        model.newGame();
        
        // Assert post-newGame state (2 cards dealt again, state reset)
        assertEquals(2, model.getPlayerCards().size());
        assertFalse(model.isGameOver(), "Game Over status should be reset, unless immediate Blackjack.");
        // Due to the random nature, we can't assert the winner is empty, but we check if it's a valid result.
        assertTrue(model.getWinner().isEmpty() || model.getWinner().equals("player") || model.getWinner().equals("dealer") || model.getWinner().equals("tie"));
    }


    @Test
    void hit_addsOneCard() {
        model.newGame();
        int initialCount = model.getPlayerCards().size();

        model.hit();

        assertEquals(initialCount + 1, model.getPlayerCards().size(), "Player should have one more card after hit.");
    }

    @Test
    void hit_playerMayBust() {
        // Running this a few times increases the chance of hitting the bust logic
        // Though, in real unit testing, this is unreliable and exactly why mocking is used.
        int busts = 0;
        for (int i = 0; i < 20; i++) {
            setUp(); // Reset model
            model.newGame();
            model.hit();
            model.hit();
            model.hit(); // Hit 3 times to increase bust probability
            
            if (model.isGameOver() && model.getWinner().equals("dealer")) {
                busts++;
            }
        }
        // Assert that at least one game was concluded by the dealer winning (player busting)
        // This is a weak assertion, but the best we can do without mocking.
        assertTrue(busts >= 1, "After multiple hits over several games, the player should eventually bust (very high probability).");
    }


    @Test
    void stand_gameEndsAndWinnerIsDetermined() {
        model.newGame();
        model.stand();
        
        // ACT
        assertTrue(model.isGameOver(), "Game must be over after stand.");
        assertFalse(model.getWinner().isEmpty(), "A winner (or tie) must be determined.");
    }
    
    
}