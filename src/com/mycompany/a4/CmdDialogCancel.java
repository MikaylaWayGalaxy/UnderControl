package com.mycompany.a4;

import com.codename1.ui.Command;
import com.codename1.ui.Dialog;
import com.codename1.ui.events.ActionEvent;

//***************************************************************************************************//
// command for dialog box button. Closes dialog box.												 //
// Made in A2																						 //
//***************************************************************************************************//
public class CmdDialogCancel extends Command
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	Dialog box;										//reference to relevant dialog box
	
	
	
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	public CmdDialogCancel(Dialog box)
	{
		super("Cancel");
		this.box = box;
	}
	
	
	
	//***********************************************************************************************//
    //                                     	    public methods                                       //
    //***********************************************************************************************//
	@Override
	public void actionPerformed(ActionEvent e)
	{
		if (box instanceof DialogText)				//if cancel is pressed when getting text, resets text
			((DialogText)box).setTextField(null);
		box.dispose();
	}
}