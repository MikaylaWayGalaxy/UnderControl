package com.mycompany.a4;

import com.codename1.charts.models.Point;
import com.codename1.ui.Graphics;
import com.codename1.ui.Transform;

//***************************************************************************************************//
// Represents a drawable rectangle.																	 //
// Made in A4.																						 //
//***************************************************************************************************//
public class Rectangle extends Shape2D
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	float width;
	float height;
	
	
	
	//***********************************************************************************************//
    //                                      	 constructor                                         //
    //***********************************************************************************************//
	public Rectangle(float width, float height)
	{
		super();
		this.width = width;
		this.height = height;
	}
	
	
	
	//***********************************************************************************************//
    //                                          public methods                                       //
    //***********************************************************************************************//
	@Override
	public void draw(Graphics g, Point pCmpRelPrnt, Point pCmpAbs)
	{
		int x = (int)Math.round(pCmpRelPrnt.getX() - width / 2.0f);
		int y = (int)Math.round(pCmpRelPrnt.getY() - height / 2.0f);
		
		Transform gTransform = Transform.makeIdentity();
		g.getTransform(gTransform);
		Transform gTransCopy = gTransform.copy();
		gTransform.translate(pCmpAbs.getX(), pCmpAbs.getY());
		gTransform.concatenate(getLocalTransforms());
		gTransform.translate(-pCmpAbs.getX(), -pCmpAbs.getY());
		g.setTransform(gTransform);
		
		g.fillRect(x, y, (int)Math.round(width), (int)Math.round(height));
		
		g.setTransform(gTransCopy);
	}
}