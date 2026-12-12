package com.mycompany.a4;

import com.codename1.ui.Component;
import com.codename1.ui.Container;
import com.codename1.ui.Dialog;
import com.codename1.ui.Label;
import com.codename1.ui.TextField;
import com.codename1.ui.layouts.*;

//***************************************************************************************************//
// Dialog box that gets text from the user.															 //
// Made in A2																						 //
//***************************************************************************************************//
public class DialogText extends Dialog
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	private TextField text;							//holds text entered by user
	
	
	
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	public DialogText(String title)
	{
		text = new TextField();
		
		setLayout(new BorderLayout());
		
		//title above textbox
		Container titleContainer = new Container(new FlowLayout(Component.CENTER));
		Label titleLabel = new Label(title);
		titleContainer.add(titleLabel);
		add(BorderLayout.NORTH, titleContainer);
		
		//editable text box
		text.setEditable(true);
		add(BorderLayout.CENTER, text);
		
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
	public String getText() { return text.getText(); }
	public TextField getTextField() { return text; }
	public void setTextField(TextField text) { this.text = text; }
	
}