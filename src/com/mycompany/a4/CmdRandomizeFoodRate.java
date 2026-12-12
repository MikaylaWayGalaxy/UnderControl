package com.mycompany.a4;

import com.codename1.ui.Command;
import com.codename1.ui.events.ActionEvent;

//***************************************************************************************************//
// Randomized food consumption rate of ant.															 //
// Made in A2																						 //
//***************************************************************************************************//
public class CmdRandomizeFoodRate extends Command
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	GameWorld target;								//reference to game world
	
	
	
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	public CmdRandomizeFoodRate(GameWorld target)
	{
		super("Randomize food rate");
		this.target = target;
	}

	
	
	
	//***********************************************************************************************//
    //                                     	    public methods                                       //
    //***********************************************************************************************//
	@Override
	public void actionPerformed(ActionEvent e)
	{
		target.randomizeFoodConsumption();
	}
}