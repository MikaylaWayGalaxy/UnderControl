package com.mycompany.a4;

import com.codename1.ui.Command;
import com.codename1.ui.Display;
import com.codename1.ui.events.ActionEvent;

//***************************************************************************************************//
// Exits program after confirming with a dialog box.												 //
// Made in A2																						 //
//***************************************************************************************************//
public class CmdExit extends Command
{
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	public CmdExit()
	{
		super("Exit");
	}

	
	
	//***********************************************************************************************//
    //                                     	    public methods                                       //
    //***********************************************************************************************//
	@Override
	public void actionPerformed(ActionEvent e)
	{
		//use popup to confirm
		DialogConfirm box = new DialogConfirm("Confirm exit?");
		box.show();
		
		if (box.getStatus())
			Display.getInstance().exitApplication();		//gracefully close application
	}
}