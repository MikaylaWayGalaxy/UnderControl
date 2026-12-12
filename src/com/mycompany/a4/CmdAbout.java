package com.mycompany.a4;

import com.codename1.ui.Command;
import com.codename1.ui.events.ActionEvent;
import com.codename1.ui.Dialog;

//***************************************************************************************************//
// Displays a dialog box with the code author's info.												 //
// Made in A2, updated in A3 and A4.																 //
//***************************************************************************************************//
public class CmdAbout extends Command
{
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	public CmdAbout()
	{
		super("About");
	}

	
	
	//***********************************************************************************************//
    //                                     	    public methods                                       //
    //***********************************************************************************************//
	@Override
	public void actionPerformed(ActionEvent e)
	{
		Dialog.show("About", "Mikayla Fulmer\nCSC 133\nFall 2026\nAssignment 4", "close", null);
	}
}