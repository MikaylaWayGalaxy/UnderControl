package com.mycompany.a4;

import com.codename1.charts.models.Point;
import com.codename1.ui.Transform;

//***************************************************************************************************//
// Abstract class that defines a game object. Object has a size, color, and location (as a 2d vector)//
// Game Objects are not allowed to be resized once made.											 //
// As of A4, objects now have 3 local transformation matrices.										 //
// Made in A1, updated in A3 and A4.																 //
//***************************************************************************************************//
public abstract class GameObject implements IDrawable, ICollider
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	private int size;								//size of of object if it were square
	private int color;								//contains the hexcode representing the RGB color
	private Transform myTranslate;					//LT for translation
	private Transform myRotate;						//LT for rotation
	private Transform myScale;						//LT for scaling
	
	
	
	//***********************************************************************************************//
    //                                        	  constructors                                       //
    //***********************************************************************************************//
	public GameObject(int size)
	{
		myTranslate = Transform.makeIdentity();		//default location is (0,0)
		myRotate = Transform.makeIdentity();
		myScale = Transform.makeIdentity();
		this.size = size;							//size must be set now, can't be changed once created
		color = 0xFFFFFF;							//default color: white
	}
	public GameObject(Point location, int size, int color)
	{
		myTranslate = Transform.makeIdentity();
		myRotate = Transform.makeIdentity();
		myScale = Transform.makeIdentity();
		translate(location.getX(), location.getY());	//translate (move) to provided location
		this.size = size;
		setColor(color);
	}
	
	//***********************************************************************************************//
    //                                        concrete methods                                       //
    //***********************************************************************************************//
	public int getSize()
	{
		return size;
	
	}
	//no setSize function, GameObjects are not allowed to be resized once created
	
	public Point getLocation()
	{
		return new Point(myTranslate.getTranslateX(), myTranslate.getTranslateY());
	}
	
	public void setLocation(Point location)
	{
		myTranslate.setTranslation(location.getX(), location.getY());	//reset matrix and translate by location x and y
	}
	
	public int getColor()
	{
		return color;
	}
	
	public void setColor(int hexcode)
	{
		color = hexcode;
	}
	
	public void translate(float x, float y)
	{
		myTranslate.translate(x, y);
	}
	
	public void rotate(float radians)
	{
		myRotate.rotate(radians, 0, 0);	//rotate about the origin?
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
	
	//define all game objects to use circular collision detection
	@Override
	public boolean collidesWith(GameObject otherObject)
	{	
		float deltaX = otherObject.getLocation().getX() - getLocation().getX();
		float deltaY = otherObject.getLocation().getY() - getLocation().getY();
		float sumRadii = (float)(getSize() / 2 + otherObject.getSize() / 2);
		return (deltaX * deltaX + deltaY * deltaY <= sumRadii * sumRadii);
	}
}