package com.mycompany.a4;

import com.codename1.ui.Button;
import com.codename1.ui.Component;
import com.codename1.ui.plaf.Border;

//***************************************************************************************************//
// Stylized button to differentiate from default look.												 //
// Made in A2, updated in A3.																		 //
//***************************************************************************************************//
public class StylizedButton extends Button
{
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	public StylizedButton(String text)
	{
		super(text);
		
		//solid, greenish blue with small black border
		getAllStyles().setBgTransparency(255);
		getAllStyles().setBgColor(0x0070FF);
		getAllStyles().setFgColor(0xFFFFFF);
		getAllStyles().setBorder(Border.createLineBorder(2, 0x000000));
		
		//add a little bit of padding, makes button bigger
		getAllStyles().setPadding(Component.TOP, 5);
		getAllStyles().setPadding(Component.LEFT, 2);
		getAllStyles().setPadding(Component.RIGHT, 2);
		getAllStyles().setPadding(Component.BOTTOM, 5);
		
		//reverse the background and foreground colors of disabled buttons
		getDisabledStyle().setBgColor(0xFFFFFF);
		getDisabledStyle().setFgColor(0x0070FF);
	}
}