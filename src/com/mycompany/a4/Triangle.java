package com.mycompany.a4;

import com.codename1.charts.models.Point;
import com.codename1.ui.Graphics;
import com.codename1.ui.Transform;

//***************************************************************************************************//
// Represents a drawable isosceles triangle.														 //
// Made in A4.																						 //
//***************************************************************************************************//
public class Triangle extends Shape2D
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	float width;									//width of the base of the triangle
	float height;									//height of the triangle
	
	
	
	//***********************************************************************************************//
    //                                      	 constructor                                         //
    //***********************************************************************************************//
	public Triangle(float width, float height)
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
		int[] xArray = new int[3];
		int[] yArray = new int[3];
		int x = (int)Math.round(pCmpRelPrnt.getX());
		int y = (int)Math.round(pCmpRelPrnt.getY());
		xArray[0] = x;										//top middle
		yArray[0] = y + (int)Math.round(height / 2.0f);
		xArray[1] = x - (int)Math.round(width / 2.0f);		//bottom left
		yArray[1] = y - (int)Math.round(height / 2.0f);
		xArray[2] = x + (int)Math.round(width / 2.0f);		//bottom right
		yArray[2] = y - (int)Math.round(height / 2.0f);
		
		Transform gTransform = Transform.makeIdentity();
		g.getTransform(gTransform);
		Transform gTransCopy = gTransform.copy();
		gTransform.translate(pCmpAbs.getX(), pCmpAbs.getY());
		gTransform.concatenate(getLocalTransforms());
		gTransform.translate(-pCmpAbs.getX(), -pCmpAbs.getY());
		g.setTransform(gTransform);
		
		g.fillPolygon(xArray, yArray, 3);
		
		g.setTransform(gTransCopy);
	}

}