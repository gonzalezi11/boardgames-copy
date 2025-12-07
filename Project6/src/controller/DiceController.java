package controller;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import model.DiceModel;

public class DiceController {
	private final String saveFile = "craps_save.dat";
	private DiceModel model;
	
	public DiceController() {
		loadGame();
	}
	
	public DiceController(DiceModel model) {
		this.model = model;
	}
	
	public void saveGame() throws FileNotFoundException, IOException {
		if (model.isGameOver()) {
			deleteSave();
			return;
		}
		
		ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(saveFile));
		out.writeObject(model);
		out.close();
		
	}
	
	public void deleteSave() {
		File file = new File(saveFile);
		if (file.exists()) {
			file.delete();
		}
		
	}
	
	private void loadGame() {
		File file = new File(saveFile);
		
		if (file.exists()) {
			try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(saveFile))) {
				Object object = in.readObject();
				model = (DiceModel) object;
			} catch (ClassNotFoundException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				model = new DiceModel();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				model = new DiceModel();
			}
			
		} else {
			model = new DiceModel();
		}
	}
	
	 public void gameEnded() {
	        deleteSave();
	 }
	
	public boolean fileExists() {
		return new File(saveFile).exists();
	}
	
	public int roll() {
		return model.roll();
	}
	
	public void newGame() {
		model.newGame();
		deleteSave();
	}
	
	public int getDie1() {
		return model.getDie1Value();
	}
	
	public int getDie2() {
		return model.getDie2Value();
	}
	
	public int getSum() {
		return model.getSum();
	}
	
	public int getCurrentPhase() {
		return model.getCurrentPhase();
	}
	
	public Integer getPoint() {
		return model.getPoint();
	}
	
	public boolean isGameOver() {
		return model.isGameOver();
	}
	
	public int getResult() {
		return model.getResult();
	}

}
