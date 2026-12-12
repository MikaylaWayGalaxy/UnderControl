package com.mycompany.a4;

import com.codename1.ui.Dialog;
import com.codename1.ui.layouts.*;
import com.codename1.ui.Label;
import com.codename1.ui.Component;
import com.codename1.ui.Container;

//***************************************************************************************************//
// Dialog box that asks the user to confirm before an action is taken.								 //
// Use for sensitive commands like closing the application.											 //
// Made in A2																						 //
//***************************************************************************************************//
public class DialogConfirm extends Dialog
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	private boolean confirm;						//whether user clicks ok button
	
	
	
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	public DialogConfirm(String text)
	{
		confirm = false;				//initialize to status to false
		
		setLayout(new BorderLayout());
		
		//centered text label
		Container textContainer = new Container(new FlowLayout(Component.CENTER));
		Label textLabel = new Label(text);
		textContainer.add(textLabel);
		add(BorderLayout.NORTH, textContainer);
		
		//button container
		Container buttons = new Container(new GridLayout(1, 2));
		
		//ok button
		StylizedButton ok = new StylizedButton("Ok");
		ok.setCommand(new CmdDialogOk(this));
		buttons.add(ok);
		
		//cancel button
		StylizedButton cancel = new StylizedButton("Cancel");
		cancel.setCommand(new CmdDialogCancel(this));
		buttons.add(cancel);
		
		add(BorderLayout.SOUTH, buttons);
	}
	
	
	
	//***********************************************************************************************//
    //                                     	    public methods                                       //
    //***********************************************************************************************//
	public boolean getStatus() { return confirm; }
	public void setStatus(boolean status) { confirm = status; }
}