package com.mycompany.a4;

import com.codename1.charts.models.Point;
import com.codename1.ui.Graphics;
import java.util.Random;

//***************************************************************************************************//
// Spider movable object. Hostile to player. Touching the ant results in losing health.				 //
// Made in A1, updated in A2, A3, and A4.															 //
//***************************************************************************************************//
public class Spider extends Movable
{
	//***********************************************************************************************//
    //                                        static constants                                       //
    //***********************************************************************************************//
	public static final int COLOR = 0x000000;	//color of spider, black
	
	
	
	
	//***********************************************************************************************//
    //                                        static variables                                       //
    //***********************************************************************************************//
	private static int maxWidth = 1000;			//largest possible X value the spider can have when moving
	private static int maxHeight = 1000;		//largest possible Y value the spider can have when moving
	
	
	
	//***********************************************************************************************//
    //                                        static functions                                       //
    //***********************************************************************************************//
	public static void setMaxWidth(int width) { maxWidth = width; }
	public static void setMaxHeight(int height) { maxHeight = height; }
	
	
	
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	private GameWorld world;				//game world this food station exists in, needed for handling collisions, would be better to use a proxy here
	
	
	
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	public Spider(Point location)
	{
		super(new Random().nextInt(51) + 50);		//random size between 50 and 100
		super.setColor(COLOR);						//use parent's set color function to initialize color
		super.setFoodLevel(-1);						//not a food consumer, set to -1 to indicate, use parent's function because of override
		setLocation(location);
		Random rng = new Random();
		setHeading(rng.nextInt(360));				//random heading between 0 and 360
		setSpeed((rng.nextInt(11) + 15) * 10);		//random speed between 150 and 250, ending in 0
	}

	
	
	//***********************************************************************************************//
    //                                     	    public methods                                       //
    //***********************************************************************************************//
	//disabling overrides
	@Override
	public void setColor(int hexcode) { /* do nothing */ }		//disable ability to change color
	@Override
	public void setFoodLevel(int foodLevel) { /* do nothing */ } //disable ability to set food level
	
	//update location
	@Override
	public void move(int elapsedms)
	{
		setHeading(getHeading() + new Random().nextInt(11) - 5);					//update heading by a random number between -5 and 5	
		float x = getLocation().getX();												//current position
		float y = getLocation().getY();
		float vx = getVelocity().getX() * (float)elapsedms / 1000.0f;
		float vy = getVelocity().getY() * (float)elapsedms / 1000.0f;
		float halfSize = getSize() / 2.0f;											//distance from center to edge, want to keep entire object within border
		
		//check if adding velocity would exit world border
		if (x + vx - halfSize < 0.0f || x + vx + halfSize > (float)maxWidth)
		{
			vx = -vx;							//reverse direction for current move
			setHeading(-getHeading());			//update heading to effect future moves
		}
		if (y + vy - halfSize < 0.0f || y + vy + halfSize > (float)maxHeight)
		{
			vy = -vy;							//reverse direction for current move
			setHeading(-180 - getHeading());	//update heading to effect future moves
		}
		
		setLocation(new Point(x + vx, y + vy));	//add velocity to current position to update position
	}
	
	//run when a new object is created to associate with the gameworld
	//needed to handle collision without passing world as a parameter of that function
	//would be better to pass as a parameter to handleCollision or use a protection proxy instead, but this way satisfies the requirements
	public void associateWithWorld(GameWorld world) { this.world = world; }
	
	//if spider collides with ant, damage it
	@Override
	public void handleCollision(GameObject otherObject)
	{
		if (otherObject instanceof Ant)
			world.collideSpider();
	}
	
	//returns a string holding the map data of this spider
	@Override
	public String toString()
	{
		String ret = "Spider: ";
		ret += "loc=(" + GameWorld.round(getLocation().getX()) + ", " + GameWorld.round(getLocation().getY()) + ") ";
		ret += "color=(" + ((getColor() & 0xFF0000) >>> 16) + ", " + ((getColor() & 0x00FF00) >>> 8) + ", " + (getColor() & 0x0000FF) + ") ";
		ret += "size=" + getSize() + " ";
		ret += "heading=" + getHeading() + " ";
		ret += "speed=" + getSpeed() + " ";
		return ret;
	}
	
	//draws the spider as a hollow isosceles (equilateral) triangle
	@Override
	public void draw(Graphics g, Point pCmpRelPrnt, Point pCmpAbs)
	{
		//construct arrays that hold vertex data
		int[] xArray = new int[3];
		int[] yArray = new int[3];
		int x = (int)Math.round(pCmpRelPrnt.getX());
		int y = (int)Math.round(pCmpRelPrnt.getY());
		xArray[0] = x - getSize() / 2;	//1st vertex is the bottom left corner
		yArray[0] = y - getSize() / 2;
		xArray[1] = x + getSize() / 2;	//2nd vertex is the bottom right corner
		yArray[1] = y - getSize() / 2;
		xArray[2] = x;					//3rd vertex is at the top middle
		yArray[2] = y + getSize() / 2;
		
		g.setColor(this.getColor());
		g.drawPolygon(xArray, yArray, 3);
		
		//could use a triangle to draw
		//new Triangle(getSize(), getSize()).draw(g, pCmpRelPrnt, pCmpAbs);
	}
}