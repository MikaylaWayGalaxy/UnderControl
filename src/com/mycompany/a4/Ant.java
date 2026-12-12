package com.mycompany.a4;

import com.codename1.charts.models.Point;
import com.codename1.ui.Graphics;

//***************************************************************************************************//
// Player controls this object. Ant has to touch all flags, while avoiding spiders, and eating food	 //
// when necessary.																					 //
// Uses singleton design pattern to enforce only having a single ant in the game.					 //
// Made in A1, updated in A2, A3, and A4.															 //
//***************************************************************************************************//
public class Ant extends Movable implements IFoodie
{
	//***********************************************************************************************//
    //                                        static constants                                       //
    //***********************************************************************************************//
	public static final int DEFAULT_MAX_SPEED = 500;
	public static final int INITIAL_SPEED = DEFAULT_MAX_SPEED / 2;
	public static final int ACCELERATION =  DEFAULT_MAX_SPEED / 10;	//amount added or subtracted from speed when accelerating or decelerating (braking)
	public static final int ROTATION_ANLGE = 10;					//angle ant rotates by when turning, increased to 10 degrees from 5 degrees because it was too slow
	public static final int INITIAL_HEALTH = 10;
	public static final int INITIAL_FOOD = 1000;
	public static final int SIZE = 75;
	public static final int INITIAL_COLOR = 0xFF0000;				//color of ant at full health, bright red
	
	
	
	//***********************************************************************************************//
    //                                        static variables                                       //
    //***********************************************************************************************//
	private static Ant instance;						//single allowed instance of Ant
	
	
	
	//***********************************************************************************************//
    //                                     	    static functions                                     //
    //***********************************************************************************************//
	//get instance of ant, used to maintain singleton status
	public static Ant getInstance()
	{
		if (instance == null)
			instance = new Ant();
		return instance;
	}
	
	
	
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	private int maximumSpeed;
	private int foodConsumptionRate;
	private int healthLevel;
	private int lastFlagReached;
	private boolean alive;
	private AntDrawing drawing;
	
	
	
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	//constructor is private, ensures ant can only be initialized in getInstance function
	private Ant()
	{
		super(SIZE);
		respawn();
	}
	
	
	
	//***********************************************************************************************//
    //                                     accessors and mutators     	                             //
    //***********************************************************************************************//
	public int getMaximumSpeed() { return maximumSpeed; }
	public void setMaximumSpeed(int speed) { maximumSpeed = speed; }
	public int getFoodConsumption() { return foodConsumptionRate; }
	public void setFoodConsumption(int rate) { foodConsumptionRate = rate; }	//required to implement IFoodie
	public int getHealthLevel() { return healthLevel; }
	public void setHealthLevel(int health) { healthLevel = health; }
	public int getLastFlagReached() { return lastFlagReached; }
	public void incrementFlagCounter() { lastFlagReached++; }					//call when the next flag in sequence is reached
	public boolean isAlive() { return alive; }

	
	
	//***********************************************************************************************//
    //                               			movement methods    	    	                     //
    //***********************************************************************************************//
	//move ant according to current speed, heading, and health
	//currently ant can move offscreen, consider restricting movement to world
	@Override
	public void move(int elapsedms)
	{
		float healthFraction = (float)healthLevel / (float)INITIAL_HEALTH;				//fraction of ant's health remaining, ant moves slower at low health
		float timeFraction = (float)elapsedms / 1000.0f;								//fraction of a second that has elapsed since last move
		float vx = (float)timeFraction * healthFraction * getVelocity().getX();
		float vy = (float)timeFraction * healthFraction * getVelocity().getY();
		setLocation(new Point(getLocation().getX() + vx, getLocation().getY() + vy));	//add velocity to current position to update position
	}
	
	//increase ant speed
	public void accelerate()
	{
		setSpeed(getSpeed() + ACCELERATION);
		if (getSpeed() > getMaximumSpeed())		//ensure speed is within maximum
			setSpeed(getMaximumSpeed());
	}
	
	//decrease ant speed
	public void brake()
	{
		setSpeed(getSpeed() - ACCELERATION);
		if (getSpeed() < 0)						//ensure speed is non-negative
			setSpeed(0);
	}
	
	//counter-clockwise rotation
	public void rotateLeft()
	{
		setHeading(getHeading() - ROTATION_ANLGE);
	}
	
	//clockwise rotation
	public void rotateRight()
	{
		setHeading(getHeading() + ROTATION_ANLGE);
	}
	
	
	
	//***********************************************************************************************//
    //                               		update state methods    	    	                     //
    //***********************************************************************************************//
	//reset data to initial values, call when the ant needs to be respawned
	public void respawn()
	{
		alive = true;
		setLocation(new Point(0.0f, 0.0f));		//initialize to (0,0), use setLocation to move to 1st flag
		setColor(INITIAL_COLOR);
		setHeading(0);
		setSpeed(INITIAL_SPEED);
		setFoodLevel(INITIAL_FOOD);
		setMaximumSpeed(DEFAULT_MAX_SPEED);
		setFoodConsumption(2);
		setHealthLevel(INITIAL_HEALTH);
		lastFlagReached = 1;
		
		drawing = new AntDrawing(getSize());	//added in A4
	}
	
	//ant takes damage, call when ant collides with a hostile object
	public void damage()
	{
		setHealthLevel(getHealthLevel() - 1);		
		setColor(getColor() - 0x100000);		//reduce brightness of red
		if (getHealthLevel() == 0)				//check if ant dies to collision damage
			alive = false;
	}
	
	//call when world ticks to decrease food level
	public void eatFood()
	{
		setFoodLevel(getFoodLevel() - getFoodConsumption());
		if (getFoodLevel() <= 0)				//check if ant dies to hunger
			alive = false;
	}
	
	//run when a collision happens with any object
	@Override
	public void handleCollision(GameObject otherObject)
	{
		otherObject.handleCollision(this);	//use other object's function to handle collisions
	}
	
	
	
	//***********************************************************************************************//
    //                               		   output methods  		  	  	  	                     //
    //***********************************************************************************************//
	//returns a string holding the map data of ant
	@Override
	public String toString()
	{
		String ret = "Ant: ";
		ret += "loc=(" + GameWorld.round(getLocation().getX()) + ", " + GameWorld.round(getLocation().getY()) + ") ";
		ret += "color=(" + ((getColor() & 0xFF0000) >>> 16) + ", " + ((getColor() & 0x00FF00) >>> 8) + ", " + (getColor() & 0x0000FF) + ") ";
		ret += "size=" + getSize() + " ";
		ret += "heading=" + getHeading() + " ";
		ret += "speed=" + getSpeed() + " ";
		ret += "maxSpeed=" + getMaximumSpeed() + " ";
		ret += "foodLevel=" + getFoodLevel() + " ";
		ret += "consumptionRate=" + getFoodConsumption();
		return ret;
	}
	
	//draws the ant drawing (multi-shape object)
	@Override
	public void draw(Graphics g, Point pCmpRelPrnt, Point pCmpAbs)
	{
		g.setColor(this.getColor());
		drawing.draw(g, pCmpRelPrnt, pCmpAbs);
	}
	
	//update ant drawing
	public void updateDrawing()
	{
		drawing.moveLegs();
	}
}