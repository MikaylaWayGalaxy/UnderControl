package com.mycompany.a4;

import com.codename1.charts.models.Point;
import com.codename1.ui.Font;
import com.codename1.ui.Graphics;
import com.codename1.ui.Transform;

//***************************************************************************************************//
// Concrete implementation of fixed game object. The goal of the game is to touch all the flags.	 //
// Made in A1, updated in A3 and A4.																 //
//***************************************************************************************************//
public class Flag extends Fixed
{
	//***********************************************************************************************//
    //                                        static constants                                       //
    //***********************************************************************************************//
	public static final int SIZE = 75;			//size of ALL flags
	public static final int COLOR = 0x0070AF;	//ALL flags are same color, cyan

	
	
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	private int sequenceNumber;
	private GameWorld world;				//game world this food station exists in, needed for handling collisions, would be better to use a proxy here
	
	
	
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	public Flag(Point location, int sequenceNumber)
	{
		super(location, SIZE);
		if (sequenceNumber < 1)
			throw new IllegalArgumentException("Flags have minimum sequence number 1");
		this.sequenceNumber = sequenceNumber;
		super.setColor(COLOR);		//sets color using parent's set color function
	}
	
	
	
	//***********************************************************************************************//
    //                                     	    public methods                                       //
    //***********************************************************************************************//
	public int getSequenceNumber() { return sequenceNumber; }
	
	@Override
	public void setColor(int hexcode) { /* do nothing */ }		//disable ability to change color of flags
	
	//run when a new object is created to associate with the gameworld
	//needed to handle collision without passing world as a parameter of that function
	//would be better to pass as a parameter to handleCollision or use a protection proxy instead, but this way satisfies the requirements
	public void associateWithWorld(GameWorld world) { this.world = world; }
	
	//run when ant touches this flag
	@Override
	public void handleCollision(GameObject otherObject)
	{
		if (otherObject instanceof Ant)
			world.touchFlag(sequenceNumber);
	}
	
	//returns a string holding the map data of this flag
	@Override
	public String toString()
	{
		String ret = "Flag: ";
		ret += "loc=(" + GameWorld.round(getLocation().getX()) + ", " + GameWorld.round(getLocation().getY()) + ") ";
		ret += "color=(" + ((getColor() & 0xFF0000) >>> 16) + ", " + ((getColor() & 0x00FF00) >>> 8) + ", " + (getColor() & 0x0000FF) + ") ";
		ret += "size=" + getSize() + " ";
		ret += "seqNum=" + getSequenceNumber();
		return ret;
	}
	
	//draws the flag as a solid isosceles (equilateral) triangle with sequence number written on top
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
		
		//draw triangle
		g.setColor(this.getColor());
		if (!isSelected())
			g.fillPolygon(xArray, yArray, 3);	//could use a Triangle class: new Triangle(getSize(), getSize()).draw(g, pCmpRelPrnt, pCmpAbs);
		else
			g.drawPolygon(xArray, yArray, 3);
		
		//get font data about the string to draw in the center
		String str = String.valueOf(sequenceNumber);	//string is sequence number written in base 10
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
		
		//draw string
		g.setColor(0xD0D0D0);			//draw text as light gray
		//g.drawString(str, x - strWidth / 2, y - 3 * strHeight / 4);	//draw text in the top-center of the triangle
		g.drawStringBaseline(str, x - strWidth / 2, y + strHeight / 2);	//draw text in the center-top of the triangle
		
		//restore g for next object
		g.setTransform(gTransCopy);
	}
	
	//returns whether a world point is inside this upright equilateral triangle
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
		
		//make sure point is inside the square surrounding the triangle
		if (!(localX >= -halfSize && localX <= halfSize && localY >= -halfSize && localY <= halfSize))
			return false;
		
		//make sure y is under the /\ shaped part of the triangle
		if (localX < 0) 						//if point is on the left side of the triangle, reflect to the right side
			localX = Math.abs(localX);
		int height = -2 * localX + halfSize;	//height of the line at the local x value
		return (localY <= height);				//if local y is less than height of the line, the point is inside the triangle
	}
}