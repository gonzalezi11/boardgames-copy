public class BattleShipBoard {
		private final int size;
		public final char[][] grid;
		
		// Creates board sets all tiles to water
		public Board() {
			this.size = size;
			this.grid = new char[size][size];
			for (int row = 0; row < 10; row++) {
				for (int col = 0; col < 10; col++) {
					grid[row][col] = 'W';
				}
			}
		}
		
		public boolean placeShip(int row, int col) {
			
		}
		
	}j
