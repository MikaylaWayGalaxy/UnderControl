package com.mycompany.a4;

import com.codename1.ui.Command;
import com.codename1.ui.events.ActionEvent;

//***************************************************************************************************//
// When triggered, allows repositioning objects in the game world.									 //
// Different naming scheme than the rest of the commands due to A3's requirements.					 //
// Made in A3																						 //
//***************************************************************************************************//
public class Position extends Command
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	GameWorld target;
	
	
	
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	public Position(GameWorld target)
	{
		super("Position");
		this.target = target;
	}

	
	
	//***********************************************************************************************//
    //                                     	    public methods                                       //
    //***********************************************************************************************//
	@Override
	public void actionPerformed(ActionEvent e)
	{
		target.setReposition(true);
	}
}