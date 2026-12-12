package com.mycompany.a4;

import com.codename1.charts.models.Point;

//***************************************************************************************************//
// Represents a game object that can move. Incorporates heading, speed, and food into a single object//
// Heading is in degrees, ranging from 0-359, with 0 being due north, and increasing clockwise.		 //
// Made in A1, updated in A4.																		 //
//***************************************************************************************************//
public abstract class Movable extends GameObject
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	private int heading;				//angle of velocity, measured in degrees from 0-359, 0 is due north, 90 is due east, specification document requires heading to be an integer
	private int speed;					//magnitude of velocity, how many pixels to move when move() is called
	private int foodLevel;				//effects how much a movable can move, 0 foodLevel results in no movement

	
	
	//***********************************************************************************************//
    //                                      	 constructors                                        //
    //***********************************************************************************************//
	public Movable(int size)			//initialize to default values
	{
		super(size);					//size is required to be defined at creation, can't resize later
		//default values
		heading = 0;
		speed = 10;
		foodLevel = -1;
		//default location = (0,0), default color = white
	}
	public Movable(Point location, int size, int color, int heading, int speed, int foodLevel)	//initialize to given values
	{
		super(location, size, color);
		setHeading(heading);
		setSpeed(speed);
		setFoodLevel(foodLevel);
	}
	
	
	
	//***********************************************************************************************//
    //                                      	  concrete methods                                   //
    //***********************************************************************************************//
	public int getHeading() { return heading; }
	
	public void setHeading(int heading)
	{
		int old = this.heading;	//save old heading for rotation
		this.heading = heading;	//update heading
		
		//ensure heading is within 0-359
		if (heading >= 360)		//if heading is too big, use modulus to get equivalent angle
			heading = heading % 360;
		while (heading < 0)		//if heading is negative, repeatedly add 360 to get equivalent angle
			heading += 360;
		
		//rotate the LT by the difference between the old heading and the new heading
		int diff = old - heading;
		rotate((float)diff * (float)Math.PI / 180.0f);
	}
	
	public int getTheta()							//theta is the angle in standard position, use for vector calculations
	{
		int theta = 90 - heading;
		return (theta >= 0) ? theta : theta + 360;	//ensure 0 <= theta <= 359
	}
	
	public int getSpeed() { return speed; }
	
	public void setSpeed(int speed)
	{
		this.speed = speed;
		if (this.speed < 0)				//validate that speed is positive or 0
			this.speed = -this.speed;
	}
	
	public Point getVelocity()
	{
		float vx = (float)(getSpeed() * Math.cos(getTheta() * Math.PI / 180.0));
		float vy = (float)(getSpeed() * Math.sin(getTheta() * Math.PI / 180.0));
		return new Point(vx, vy);
	}
	
	public int getFoodLevel() { return foodLevel; }
	
	public void setFoodLevel(int foodLevel)
	{
		this.foodLevel = foodLevel;
		if (this.foodLevel < 0)			//validate that foodLevel is positive or zero
			this.foodLevel = -this.foodLevel;
	}
	
	
	
	//***********************************************************************************************//
    //                                      	  abstract methods                                   //
    //***********************************************************************************************//
	public abstract void move(int elapsedms);		//update position according to speed, heading, and foodLevel
}
//todo: set x and y, adjust x and y?