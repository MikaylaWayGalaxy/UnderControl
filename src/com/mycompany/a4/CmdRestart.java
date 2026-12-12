package com.mycompany.a4;

import com.codename1.ui.Command;
import com.codename1.ui.Display;
import com.codename1.ui.events.ActionEvent;

//***************************************************************************************************//
// Restarts game after confirming with a dialog box.												 //
// Made in A3																						 //
//***************************************************************************************************//
public class CmdRestart extends Command
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	GameWorld target;								//reference to game world
	
	
	
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	public CmdRestart(GameWorld world)
	{
		super("Restart");
		target = world;
	}

	
	
	//***********************************************************************************************//
    //                                     	    public methods                                       //
    //***********************************************************************************************//
	@Override
	public void actionPerformed(ActionEvent e)
	{
		//use popup to confirm
		DialogConfirm box = new DialogConfirm("Confirm restart game?");
		box.show();
		
		if (box.getStatus())
		{
			target.setLives(4, false);			//set lives to 1 more than normal starting amount, restartGame() decrements
			target.restartGame();
		}
	}
}