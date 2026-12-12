package com.mycompany.a4;

import com.codename1.charts.models.Point;

//***************************************************************************************************//
// Represents a fixed/stationary/unmoving game object.												 //
// Changed in A3 to now be movable via selection only.												 //
// Made in A1, updated in A3.																		 //
//***************************************************************************************************//
public abstract class Fixed extends GameObject implements ISelectable
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	private boolean selected;
	
	
	
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	//sets unchangeable fields in constructor
	public Fixed(Point location, int size)
	{
		super(size);
		super.setLocation(location);
		selected = false;
	}
	
	
	
	//***********************************************************************************************//
    //                                    	 	    methods 	                                     //
    //***********************************************************************************************//
	//moves object, only possible if selected
	@Override
	public void setLocation(Point location)
	{
		if (selected)
			super.setLocation(location);
	}
	
	//sets whether this object is selected or not
	@Override
	public void setSelected(boolean b) { selected = b; }
	
	//checks if this object is selected
	@Override
	public boolean isSelected() { return selected; }
}