package com.mycompany.a4;

import com.codename1.charts.models.Point;
import com.codename1.ui.Graphics;
import com.codename1.ui.Transform;

//***************************************************************************************************//
// Represents a drawable circle.																	 //
// Made in A4.																						 //
//***************************************************************************************************//
public class Circle extends Shape2D
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	float radius;
	
	
	
	//***********************************************************************************************//
    //                                      	 constructor                                         //
    //***********************************************************************************************//
	public Circle(float radius)
	{
		super();
		this.radius = radius;
	}
	
	
	
	//***********************************************************************************************//
    //                                          public methods                                       //
    //***********************************************************************************************//
	@Override
	public void draw(Graphics g, Point pCmpRelPrnt, Point pCmpAbs)
	{
		int x = (int)Math.round(pCmpRelPrnt.getX() - radius);
		int y = (int)Math.round(pCmpRelPrnt.getY() - radius);
		
		Transform gTransform = Transform.makeIdentity();
		g.getTransform(gTransform);
		Transform gTransCopy = gTransform.copy();
		gTransform.translate(pCmpAbs.getX(), pCmpAbs.getY());
		gTransform.concatenate(getLocalTransforms());
		gTransform.translate(-pCmpAbs.getX(), -pCmpAbs.getY());
		g.setTransform(gTransform);
		
		g.fillArc(x, y, (int)Math.round(2.0f* radius), (int)Math.round(2.0f* radius), 0, 360);		//todo: if selectable object use draw or fill
		
		g.setTransform(gTransCopy);
	}
}