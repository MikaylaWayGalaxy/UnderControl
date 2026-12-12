package com.mycompany.a4;

import com.codename1.charts.models.Point;
import com.codename1.ui.Font;
import com.codename1.ui.Graphics;
import com.codename1.ui.Transform;

import java.util.Random;

//***************************************************************************************************//
// Concrete implementation of fixed game object. Refills the player's food so they can keep moving.	 //
// Made in A1, updated in A3 and A4.																 //
//***************************************************************************************************//
public class FoodStation extends Fixed
{
	//***********************************************************************************************//
    //                                        static constants                                       //
    //***********************************************************************************************//
	public static final int ACTIVE_COLOR = 0x006400;		//color of food station when active, dark green
	public static final int INACTIVE_COLOR = 0x55FF55;		//color of food station when inactive, light green
	
	
	
	//***********************************************************************************************//
    //                                        static functions                                       //
    //***********************************************************************************************//
	public static int sizeFromCapacity(int capacity) { return capacity / 2; }				//function describing how to scale size proportional to capacity
	public static int randomCapacity() { return (new Random().nextInt(16) + 10) * 10; }	//random int between 100-250, always divisible by 10
	
	
	
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	private int capacity;
	private boolean active;
	private GameWorld world;				//game world this object exists in, needed for handling collisions, would be better to use a proxy here
	
	
	
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	public FoodStation(Point location, int capacity)
	{
		super(location, sizeFromCapacity(capacity));
		this.capacity = capacity;
		active = true;
		setColor(ACTIVE_COLOR);
	}
	
	
	
	//***********************************************************************************************//
    //                                     	    public methods                                       //
    //***********************************************************************************************//
	public int getCapacity() { return capacity; }
	public boolean isActive() { return active; }
	
	public void eat()					//call this function when a food consumer uses this food station
	{
		if (active)
		{
			capacity = 0;				//sets capacity to 0, size is still based on initial capacity
			setColor(INACTIVE_COLOR);
			active = false;
		}
	}
	
	//run when a new object is created to associate with the gameworld
	//needed to handle collision without passing world as a parameter of that function
	//would be better to pass as a parameter to handleCollision or use a protection proxy instead, but this way satisfies the requirements
	public void associateWithWorld(GameWorld world) { this.world = world; }
	
	//run when ant touches this food station
	@Override
	public void handleCollision(GameObject otherObject)
	{
		if (otherObject instanceof Ant)
		{
			if (world.touchFoodStationAt(getLocation()))		//eat this food station
				world.addFoodStation();							//if successful, add another food station
		}
	}
	
	//returns a string holding the map data of this food station
	@Override
	public String toString()
	{
		String ret = "FoodStation: ";
		ret += "loc=(" + GameWorld.round(getLocation().getX()) + ", " + GameWorld.round(getLocation().getY()) + ") ";
		ret += "color=(" + ((getColor() & 0xFF0000) >>> 16) + ", " + ((getColor() & 0x00FF00) >>> 8) + ", " + (getColor() & 0x0000FF) + ") ";
		ret += "size=" + getSize() + " ";
		ret += "capacity=" + getCapacity();
		return ret;
	}
	
	//draws the food station as a solid square with capacity written on top
	@Override
	public void draw(Graphics g, Point pCmpRelPrnt, Point pCmpAbs)
	{
		int x = (int)Math.round(pCmpRelPrnt.getX()) - getSize() / 2;
		int y = (int)Math.round(pCmpRelPrnt.getY())  - getSize() / 2;
		
		//draw rectangle
		g.setColor(this.getColor());
		if (!isSelected())
			g.fillRect(x, y, getSize(), getSize());		//could replace with Rectangle class new Rectangle(getSize(), getSize()).draw(g, pCmpRelPrnt, pCmpAbs);
			//new Rectangle(getSize(), getSize()).draw(g, pCmpRelPrnt, pCmpAbs);
		else
			g.drawRect(x, y, getSize(), getSize());
		
		//get font data about the string to draw in the center
		String str = String.valueOf(capacity);		//string is capacity written in base 10
		Font f = g.getFont();
		int strWidth = f.stringWidth(str);
		int strHeight = f.getHeight();
		
		//mirror g's transform along the horizontal axis to make text appear normal
		Transform gTransform = Transform.makeIdentity();
		g.getTransform(gTransform);					//get the transform in g
		Transform gTransCopy = gTransform.copy();	//copy to restore it later
		gTransform.translate(pCmpAbs.getX() , pCmpAbs.getY());			//translate back to original position
		gTransform.scale(1.0f, -1.0f);				//mirror along the horizontal axis
		gTransform.translate(-pCmpAbs.getX(), -pCmpAbs.getY());			//translate to origin
		g.setTransform(gTransform);
		
		//draw the text in the middle
		g.setColor(0xD0D0D0);		//draw text as light gray
		g.drawString(str, x + getSize() / 2 - strWidth / 2, y + getSize() / 2 - strHeight / 2);	//draw text in the center of the object
		
		//restore g for next object
		g.setTransform(gTransCopy);
	}
	
	//returns whether a world point is inside this square shaped object
	@Override
	public boolean contains(float worldX, float worldY)
	{
		//transform world coords to local coords
		Transform invLocal = Transform.makeIdentity();
		try
		{
			getLocalTransforms().getInverse(invLocal);			//get inverse of local transforms
		} catch (Transform.NotInvertibleException e)			//inside try-catch block in case the matrix is not invertible
		{
			System.out.println("LT is not invertible");
			return false;
		}
		float[] localXY = new float[2];
		localXY[0] = worldX;
		localXY[1] = worldY;
		invLocal.transformPoint(localXY, localXY);
		
		//store relevant data into these integers
		int localX = (int)Math.round(localXY[0]);
		int localY = (int)Math.round(localXY[1]);
		int halfSize = getSize() / 2;
		
		//check if point is inside the square
		return (localX >= -halfSize && localX <= halfSize && localY >= -halfSize && localY <= halfSize);
	}
}
//todo: check for negative capacity?