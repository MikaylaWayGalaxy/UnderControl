package com.mycompany.a4;

import com.codename1.ui.Command;
import com.codename1.ui.Dialog;
import com.codename1.ui.events.ActionEvent;

//***************************************************************************************************//
// Command for dialog box button. Confirms button is pressed.										 //
// Made in A2																						 //
//***************************************************************************************************//
public class CmdDialogOk extends Command
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	Dialog box;										//reference to relevant dialog box
	
	
	
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	public CmdDialogOk(Dialog box)
	{
		super("Ok");
		this.box = box;
	}
	
	
	
	//***********************************************************************************************//
    //                                     	    public methods                                       //
    //***********************************************************************************************//
	@Override
	public void actionPerformed(ActionEvent e)
	{
		if (box instanceof DialogConfirm)				//if pressed inside confirmation box, ok is confirm
			((DialogConfirm)box).setStatus(true);
		box.dispose();
	}
}