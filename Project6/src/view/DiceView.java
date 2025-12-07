package view;

import controller.DiceController;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class DiceView {

    private DiceController controller;

    public Scene createScene(Runnable goHome) {

        controller = new DiceController();

        Label die1Label = new Label();
        Label die2Label = new Label();
        Label sumLabel = new Label();
        Label phaseLabel = new Label();
        Label pointLabel = new Label();
        Label resultLabel = new Label();

        Button rollBtn = new Button("Roll Dice");
        Button newGameBtn = new Button("New Game");
        Button homeBtn = new Button("Back to Main Menu");

        rollBtn.setOnAction(e -> {
            controller.roll();
            update(die1Label, die2Label, sumLabel, phaseLabel, pointLabel, resultLabel);
            save();
        });

        newGameBtn.setOnAction(e -> {
            controller.newGame();
            update(die1Label, die2Label, sumLabel, phaseLabel, pointLabel, resultLabel);
        });

        homeBtn.setOnAction(e -> goHome.run());

        VBox root = new VBox(12,
                die1Label, die2Label, sumLabel, phaseLabel,
                pointLabel, resultLabel,
                rollBtn, newGameBtn, homeBtn
        );

        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-padding: 20; -fx-font-size: 18;");

        update(die1Label, die2Label, sumLabel, phaseLabel, pointLabel, resultLabel);

        return new Scene(root, 400, 450);
    }

    private void update(Label d1, Label d2, Label sum, Label phase, Label point, Label result) {
        d1.setText("Die 1: " + controller.getDie1());
        d2.setText("Die 2: " + controller.getDie2());
        sum.setText("Sum: " + controller.getSum());

        phase.setText(controller.getCurrentPhase() == 0 ?
                "Phase: Come Out Roll" : "Phase: Point Phase");

        if (controller.getPoint() == null)
            point.setText("Point: (none)");
        else
            point.setText("Point: " + controller.getPoint());

        if (controller.isGameOver()) {
            if (controller.getResult() == 1)
                result.setText("Result: YOU WIN!");
            else if (controller.getResult() == 2)
                result.setText("Result: YOU LOSE!");
        } else {
            result.setText("Result: Keep Rolling...");
        }
    }

    private void save() {
        try {
            controller.saveGame();
        } catch (Exception ignored) {}
    }
}
