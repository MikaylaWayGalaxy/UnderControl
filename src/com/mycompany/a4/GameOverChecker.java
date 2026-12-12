package com.mycompany.a4;

import java.util.Observable;
import java.util.Observer;
import com.codename1.ui.Dialog;
import com.codename1.ui.Display;

//***************************************************************************************************//
// Observer that checks for life loss and game over.												 //
// Made in A2																						 //
//***************************************************************************************************//
public class GameOverChecker implements Observer
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	private Game target;							//instance of game, needed to pause the game
	private boolean active;							//flag for if conditions are already being checked
	
	
	
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	public GameOverChecker(Game target)
	{
		this.target = target;
		active = false;
	}
	
	//***********************************************************************************************//
    //                                     	    public methods                                       //
    //***********************************************************************************************//
	@Override
	public void update(Observable ob, Object arg)
	{
		if (ob instanceof GameWorld)
		{
			GameWorld world = (GameWorld)ob;
			
			if (active)				//if enabled, status is already being checked, skip this update
				return;
			active = true;			//if reached, game is not already being checked, prevent other calls from checking while this is active
			
			//lose a life and restart game
			if (!Ant.getInstance().isAlive())
			{
				target.pause();		//pause game to prevent checking for dead ant while inside the dialog box
				
				Dialog.show("Lose a life", "You died", "close", null);
				world.restartGame();
				
				target.play();		//resumes game after dialog is closed and game has finished restarting
			}
			
			//game over, loss
			if (world.getLives() == 0)
			{
				target.pause();		//pause game to prevent redrawing, not necessary but avoids weird game over screens
				Dialog.show("Game over", "You lose", "close", null);
				Display.getInstance().exitApplication();		//gracefully close application
			}
			
			//game over, won
			if (world.gameWon())
			{
				target.pause();		//pause game to prevent redrawing, not necessary but avoids weird game over screens
				Dialog.show("Game over", "You won!", "close", null);
				Display.getInstance().exitApplication();		//gracefully close application
			}
			
			active = false;			//finished checking, return to inactive state to allow future calls to check again
		}
	}
}