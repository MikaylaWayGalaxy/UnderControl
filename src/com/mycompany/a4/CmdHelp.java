package com.mycompany.a4;

import com.codename1.ui.Command;
import com.codename1.ui.Dialog;
import com.codename1.ui.events.ActionEvent;

//***************************************************************************************************//
// Displays a dialog box with keybinding info.														 //
// Made in A2																						 //
//***************************************************************************************************//
public class CmdHelp extends Command
{
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	public CmdHelp()
	{
		super("Help");
	}
	
	

	//***********************************************************************************************//
    //                                     	    public methods                                       //
    //***********************************************************************************************//
	@Override
	public void actionPerformed(ActionEvent e)
	{
		Dialog.show("About", "a: accelerate\nb: break\n l: turn left\nr: turn right\nc: randomize food consumption\n", "close", null);
	}
}