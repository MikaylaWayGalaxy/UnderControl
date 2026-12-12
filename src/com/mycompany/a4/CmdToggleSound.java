package com.mycompany.a4;

import com.codename1.ui.Command;
import com.codename1.ui.events.ActionEvent;
import com.codename1.ui.CheckBox;

//***************************************************************************************************//
// Changes sound. Works with checkboxes.															 //
// Made in A2																						 //
//***************************************************************************************************//
public class CmdToggleSound extends Command
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	GameWorld target;								//reference to game world
	
	
	
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	public CmdToggleSound(GameWorld target)
	{
		super("Sound: ");
		this.target = target;
	}

	
	
	//***********************************************************************************************//
    //                                     	    public methods                                       //
    //***********************************************************************************************//
	@Override
	public void actionPerformed(ActionEvent e)
	{
		if (e.getComponent() instanceof CheckBox)
		{
			if (((CheckBox)e.getComponent()).isSelected())		//uses checkbox to set sound
				target.setSound(true);
			else
				target.setSound(false);
		}
		else
			target.toggleSound();								//when called outside of a checkbox, just toggle
	}
}