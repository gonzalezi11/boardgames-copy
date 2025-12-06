private void startGame1() {
    System.out.println("Starting Game 1...");

    BattleshipGame.BattleshipFX bs = new BattleshipGame.BattleshipFX();
    Scene battleshipScene = bs.createScene(primaryStage, this::showHomeScreen);

    primaryStage.setTitle("Battle Ship");
    primaryStage.setScene(battleshipScene);
}
