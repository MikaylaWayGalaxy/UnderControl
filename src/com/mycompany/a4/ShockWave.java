package com.mycompany.a4;

import com.codename1.charts.models.Point;
import com.codename1.ui.Graphics;
import java.util.Random;

public class ShockWave extends Movable
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	Point[] controlPoints;						//array containing the 4 control points used to draw the shock wave
	int elapsedTime;							//total elapsed time of the shockwave
	int despawnTime;							//the time that must elapse for the object to be despawned
	
	
	
	//***********************************************************************************************//
    //                                      	 constructors                                        //
    //***********************************************************************************************//
	public ShockWave(Point location, int worldSize)
	{
		super(0);								//size isn't used in this implementation
		setLocation(location);
		setColor(0xFFA500);						//set color to orange
		Random rng = new Random();
		setHeading(rng.nextInt(360));			//random heading from 0 -> 359 degrees
		setSpeed(Ant.INITIAL_SPEED + (int)Math.round(Ant.INITIAL_SPEED * (rng.nextInt(5) / 10 - 0.2)));	//initial ant speed + that times a random number from -0.2 to 0.2
		
		//calculate life time of the shock wave
		elapsedTime = 0;
		int tickTime = 20;						//hardcode update time to be 20 ms, should probably change to use a variable or a static constant
		despawnTime = worldSize * tickTime / 5;	//this calculation makes the shock wave despawn a little bit after they reach the end of the screen
		
		//generate 4 random points
		controlPoints = new Point[4];
		for (int i = 0; i < 4; i++)
		{
			float x = rng.nextFloat() - 0.5f;	//random point with x and y between -0.5 and 0.5 (local space)
			float y = rng.nextFloat() - 0.5f;
			x *= 4 * Ant.SIZE;					//stretch points so that they are at most 4 times bigger than the ant
			y *= 4 * Ant.SIZE;
			controlPoints[i] = new Point(x, y);
		}
	}
	
	
	
	//***********************************************************************************************//
    //                                          public methods                                       //
    //***********************************************************************************************//
	//move the shock wave along its heading
	@Override
	public void move(int elapsedms)
	{
		elapsedTime += elapsedms;														//update elasped time of shock wave
		float timeFraction = (float)elapsedms / 1000.0f;								//fraction of a second that has elapsed since last move
		float vx = (float)timeFraction * getVelocity().getX();
		float vy = (float)timeFraction * getVelocity().getY();
		setLocation(new Point(getLocation().getX() + vx, getLocation().getY() + vy));	//add velocity to current position to update position
	}
	
	//if true, the shock wave has lived long enough to be despawned
	public boolean shouldDespawn()
	{
		return (elapsedTime >= despawnTime);
	}
	
	//collisions with the shock wave do nothing
	@Override
	public void handleCollision(GameObject otherObject) { /* do nothing */ }

	//draw the shock wave as a cubic Bezier curve
	@Override
	public void draw(Graphics g, Point pCmpRelPrnt, Point pCmpAbs)
	{
		g.setColor(getColor());
		drawCubicBezierCurve(g, pCmpRelPrnt, controlPoints);
	}
	
	//returns a string containing the map data of the shock wave
	@Override
	public String toString()
	{
		String ret = "Shock wave: ";
		ret += "loc=(" + GameWorld.round(getLocation().getX()) + ", " + GameWorld.round(getLocation().getY()) + ") ";
		ret += "color=(" + ((getColor() & 0xFF0000) >>> 16) + ", " + ((getColor() & 0x00FF00) >>> 8) + ", " + (getColor() & 0x0000FF) + ") ";
		ret += "heading=" + getHeading() + " ";
		ret += "speed=" + getSpeed() + " ";
		ret += "elapsedTime=" + elapsedTime + " ";
		ret += "controlPoints=(" + GameWorld.round(controlPoints[0].getX()) + ", " + GameWorld.round(controlPoints[0].getY()) + ")";
		ret += ",(" + GameWorld.round(controlPoints[1].getX()) + ", " + GameWorld.round(controlPoints[1].getY()) + ")";
		ret += ",(" + GameWorld.round(controlPoints[2].getX()) + ", " + GameWorld.round(controlPoints[2].getY()) + ")";
		ret += ",(" + GameWorld.round(controlPoints[3].getX()) + ", " + GameWorld.round(controlPoints[3].getY()) + ") ";
		return ret;
	}
	
	
	
	//***********************************************************************************************//
    //                                     	   private methods                                       //
    //***********************************************************************************************//
	//draw a cubic Bezier curve using a recursive cut-in-half algorithm
	private void drawCubicBezierCurve(Graphics g, Point pCmpRelPrnt, Point[] controlPoints)
	{
		if (basicallyStraight(controlPoints))
		{
			int x1 = (int)Math.round(controlPoints[0].getX() + pCmpRelPrnt.getX());
			int y1 = (int)Math.round(controlPoints[0].getY() + pCmpRelPrnt.getY());
			int x2 = (int)Math.round(controlPoints[3].getX() + pCmpRelPrnt.getX());
			int y2 = (int)Math.round(controlPoints[3].getY() + pCmpRelPrnt.getY());
			g.drawLine(x1, y1, x2, y2);
		}
		else
		{
			Point[] left = new Point[4];
			Point[] right = new Point[4];
			subDivide(controlPoints, left, right);
			drawCubicBezierCurve(g, pCmpRelPrnt, left);
			drawCubicBezierCurve(g, pCmpRelPrnt, right);
		}
	}
	
	//subdivide Q into R (left side) and S (right side)
	private void subDivide(Point[] Q, Point[] R, Point[] S)
	{
		R[0] = Q[0];
		R[1] = scalePoint(0.5f, addPoints(Q[0], Q[1]));											//R[1] = 0.5 * (Q[0] + Q[1])
		R[2] = addPoints(scalePoint(0.5f, R[1]), scalePoint(0.25f, addPoints(Q[1], Q[2])));		//R[2] = 0.5 * R[1] + 0.25 * (Q[1] + Q[2])
		S[3] = Q[3];
		S[2] = scalePoint(0.5f, addPoints(Q[2], Q[3]));											//S[2] = 0.5 * (Q[2] + Q(3))
		S[1] = addPoints(scalePoint(0.5f, S[2]), scalePoint(0.25f, addPoints(Q[1], Q[2])));		//S[1] = 0.5 * S[2] + 0.25 * (Q[1] + Q[2])
		R[3] = S[0] = scalePoint(0.5f, addPoints(R[2], S[1]));									//R[3] = S[0] = 0.5 * (R[2] + S[1])
	}
	
	//returns whether the curve in Q is basically straight
	private boolean basicallyStraight(Point[] Q)
	{
		float epsilon = 0.5f;								//some small number that determines how straight the curve has to be
		float distDirect = distance(Q[0], Q[3]);			//distance from beginning to end directly
		float distPath = 0.0f;								//distance along the path
		for (int i = 0; i < Q.length - 1; i++)
			distPath += distance(Q[i], Q[i + 1]);
		return (Math.abs(distPath - distDirect) < epsilon);	//if the difference between the distances is small enough, the curve is basically straight
		
	}
	
	//returns the vector addition of 2 points
	private Point addPoints(Point p1, Point p2)
	{
		return new Point(p1.getX() + p2.getX(), p1.getY() + p2.getY());
	}
	
	//returns the scalar multiplication of a point
	private Point scalePoint(float scalar, Point p)
	{
		return new Point(scalar * p.getX(), scalar * p.getY());
	}
	
	//returns the distance between 2 points
	private float distance(Point p1, Point p2)
	{
		return (float)Math.sqrt((p2.getX() - p1.getX()) * (p2.getX() - p1.getX()) + (p2.getY() - p1.getY()) * (p2.getY() - p1.getY()));
	}
}