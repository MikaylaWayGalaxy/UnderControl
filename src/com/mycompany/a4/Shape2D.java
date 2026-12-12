package com.mycompany.a4;

import com.codename1.charts.models.Point;
import com.codename1.ui.Transform;

//***************************************************************************************************//
// Abstract class for a drawable and transformable 2D shape.										 //
// Made in A4.																						 //
//***************************************************************************************************//
public abstract class Shape2D implements IDrawable
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	private Transform myTranslate;					//LT for translation
	private Transform myRotate;						//LT for rotation
	private Transform myScale;						//LT for scaling
	
	
	
	//***********************************************************************************************//
    //                                        	  constructors                                       //
    //***********************************************************************************************//
	public Shape2D()
	{
		myTranslate = Transform.makeIdentity();
		myRotate = Transform.makeIdentity();
		myScale = Transform.makeIdentity();
	}
	
	
	//***********************************************************************************************//
    //                                        concrete methods                                       //
    //***********************************************************************************************//
	public Point getLocation()
	{
		return new Point(myTranslate.getTranslateX(), myTranslate.getTranslateY());
	}
	
	public void translate(float x, float y)
	{
		myTranslate.translate(x, y);
	}
	
	public void rotate(float radians)
	{
		myRotate.rotate(radians, 0, 0);
	}
	
	public void scale(float x, float y)
	{
		myScale.scale(x, y);
	}
	
	//return a transform containing TRS
	public Transform getLocalTransforms()
	{
		Transform local = Transform.makeIdentity();
		local.concatenate(myTranslate);
		local.concatenate(myRotate);
		local.concatenate(myScale);
		return local;
	}
}