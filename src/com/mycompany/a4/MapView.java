package com.mycompany.a4;

import com.codename1.charts.models.Point;
import com.codename1.ui.Container;
import com.codename1.ui.Graphics;
import com.codename1.ui.plaf.Border;
import java.util.Observable;
import java.util.Observer;
import com.codename1.ui.Transform;

//***************************************************************************************************//
// Container that displays the game map. Observes game world to keep display up to date.			 //
// Draws the various game objects using their draw method. Also prints map data to the console.		 //
// Made in A2, updated in A3 and A4.																 //
//***************************************************************************************************//
public class MapView extends Container implements Observer
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	private GameWorld world;					//reference to game world, needed to draw objects
	private Transform theVTM;					//viewing transformation matrix
	private float windowTop;					//top coord of world window
	private float windowBottom;
	private float windowLeft;
	private float windowRight;
	private Point prevPointerLoc;				//previous pointer location, used to pan when dragging
	
	
	
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	public MapView()
	{
		getAllStyles().setBorder(Border.createLineBorder(2, 0xFF0000));	//add a 2 pixel, red border around the map
		theVTM = Transform.makeIdentity();
		windowBottom = windowLeft = 0.0f;
		windowTop = 639.0f / 2.0f;				//initialize to a temporary value
		windowRight = 931.0f / 2.0f;			//overwritten when setupWorldWindow is called
		prevPointerLoc = new Point(-1.0f, -1.0f);
	}

	
	
	//***********************************************************************************************//
    //                                     	    public methods                                       //
    //***********************************************************************************************//
	//Call after map has been resized by border layout to set window size to be half of the actual size.
	//Initializes aspect ratio.
	public void setupWorldWindow()
	{
		windowBottom = windowLeft = 0.0f;
		windowTop = getHeight() / 2.0f;				//half size to help with floating point imprecision
		windowRight = getWidth() / 2.0f;			//numbers greater than 1000 cause a rounding error
		calcVTM();									//recalculate the VTM using the new world window
	}
	
	//print map data to console
	@Override
	public void update(Observable ob, Object args)
	{
		if (ob instanceof GameWorld)
		{
			world = (GameWorld)ob;				//update reference
			world.map();						//print data to console
			repaint();							//redraw the screen
		}
	}
	
	//draw all game objects
	//draw in order: food -> flags -> spiders -> ant -> shock waves
	//ensures higher priority objects are on top
	@Override
	public void paint(Graphics g)
	{
		GameObjectIterator it;										//iterator to loop through game objects
		GameObject current;											//current object
		Transform gCurrentTrans = Transform.makeIdentity();			//gets the local transformations of the current object
		Point locationRelativeParent = new Point((float)getX(), (float)getY());	//location of MapView relative to its parent (not absolute location)
		Point absoluteLocation = new Point((float)getAbsoluteX(), (float)getAbsoluteY());
		
		//apply the VTM to the graphics object
		//note: matrix multiplications are applied in reverse order in CN1 Transform
		Transform gTransform = Transform.makeIdentity();
		g.getTransform(gTransform);									//get the transform in g
		gTransform.translate(getAbsoluteX(), getAbsoluteY());		//translate back to original position
		gTransform.concatenate(theVTM);								//multiply by the VTM
		gTransform.translate(-getAbsoluteX(), -getAbsoluteY());		//translate to origin
		g.setTransform(gTransform);
		
		//food stations
		it = world.objectIterator();
		while (it.hasNext())
		{
			current = it.getNext();
			if (current instanceof FoodStation)
			{
				g.getTransform(gCurrentTrans);
				gCurrentTrans.translate(getAbsoluteX(), getAbsoluteY());
				gCurrentTrans.concatenate(current.getLocalTransforms());
				gCurrentTrans.translate(-getAbsoluteX(), -getAbsoluteY());
				g.setTransform(gCurrentTrans);
				current.draw(g, locationRelativeParent, absoluteLocation);
				g.setTransform(gTransform);
			}
		}
		
		//flags
		it = world.objectIterator();
		while (it.hasNext())
		{
			current = it.getNext();
			if (current instanceof Flag)
			{
				g.getTransform(gCurrentTrans);
				gCurrentTrans.translate(getAbsoluteX(), getAbsoluteY());
				gCurrentTrans.concatenate(current.getLocalTransforms());
				gCurrentTrans.translate(-getAbsoluteX(), -getAbsoluteY());
				g.setTransform(gCurrentTrans);
				current.draw(g, locationRelativeParent, absoluteLocation);
				g.setTransform(gTransform);
			}
		}
		
		//spiders
		it = world.objectIterator();
		while (it.hasNext())
		{
			current = it.getNext();
			if (current instanceof Spider)
			{
				g.getTransform(gCurrentTrans);
				gCurrentTrans.translate(getAbsoluteX(), getAbsoluteY());
				gCurrentTrans.concatenate(current.getLocalTransforms());
				gCurrentTrans.translate(-getAbsoluteX(), -getAbsoluteY());
				g.setTransform(gCurrentTrans);
				current.draw(g, locationRelativeParent, absoluteLocation);
				g.setTransform(gTransform);
			}
		}
		
		//ant
		g.getTransform(gCurrentTrans);
		gCurrentTrans.translate(getAbsoluteX(), getAbsoluteY());
		gCurrentTrans.concatenate(Ant.getInstance().getLocalTransforms());
		gCurrentTrans.translate(-getAbsoluteX(), -getAbsoluteY());
		g.setTransform(gCurrentTrans);
		Ant.getInstance().draw(g, locationRelativeParent, absoluteLocation);
		g.setTransform(gTransform);
		
		//shock waves
		it = world.objectIterator();
		while (it.hasNext())
		{
			current = it.getNext();
			if (current instanceof ShockWave)
			{
				g.getTransform(gCurrentTrans);
				gCurrentTrans.translate(getAbsoluteX(), getAbsoluteY());
				gCurrentTrans.concatenate(current.getLocalTransforms());
				gCurrentTrans.translate(-getAbsoluteX(), -getAbsoluteY());
				g.setTransform(gCurrentTrans);
				current.draw(g, locationRelativeParent, absoluteLocation);
				g.setTransform(gTransform);
			}
		}
		
		//reset transformations on the graphics object
		g.resetAffine();
	}
	
	//allows selection and repositioning using pointer while game is paused
	@Override
	public void pointerPressed(int x, int y)
	{	
		//x and y are the screen coords
		int displayX = x - getAbsoluteX();				//get display coords by subtracting absolute x and y
		int displayY = y - getAbsoluteY();
		Transform invVTM = Transform.makeIdentity();
		try
		{
			theVTM.getInverse(invVTM);					//get the inverse of the VTM
		} catch (Transform.NotInvertibleException e)	//inside try-catch block in case the matrix is not invertible
		{
			System.out.println("VTM is not invertible");
			return;
		}
		float[] worldXY = new float[2];					//applying the inverse VTM gives world coords
		worldXY[0] = (float)displayX;
		worldXY[1] = (float)displayY;
		invVTM.transformPoint(worldXY, worldXY);
		
		//if reposition flag is set, move selected to this position
		if (world.getReposition())
		{
			GameObjectIterator it = world.objectIterator();
			while (it.hasNext())
			{
				GameObject current = it.getNext();
				if (current instanceof ISelectable)
				{
					if (((ISelectable)current).isSelected())
						current.setLocation(new Point(worldXY[0], worldXY[1]));
				}
			}
			world.setReposition(false);
		}
		
		//select any objects clicked on (pause mode only)
		if (world.getPaused())
		{
			GameObjectIterator it = world.objectIterator();
			while (it.hasNext())
			{
				GameObject current = it.getNext();
				if (current instanceof ISelectable)			//only check selectable objects
				{
					ISelectable currentSelectable = (ISelectable)current;
					currentSelectable.setSelected(currentSelectable.contains(worldXY[0], worldXY[1]));
				}
			}
		}
		
		//redraw the world
		repaint();
	}
	
	//zoom in or out of the world window
	public void zoom(float factor)
	{
		//calculate new values based on zooming factor
		float newLeft = windowLeft + windowLeft * factor;
		float newRight = windowRight - windowRight * factor;
		float newTop = windowTop - windowTop * factor;
		float newBottom = windowBottom + windowBottom * factor;
		float newWidth = newRight - newLeft;
		float newHeight = newTop - newBottom;
		
		//if user tries to zoom in or out too much, prevent this zoom
		if(newWidth <= 1000.0f && newHeight <= 1000.0f && newWidth > 0.0f && newHeight > 0.0f)
		{
			windowLeft = newLeft;
			windowRight = newRight;
			windowTop = newTop;
			windowBottom = newBottom;
		}
		else
		{
			System.out.println("Can't zoom any further");
		}
		
		//recalculate the VTM and repaint the screen
		calcVTM();
		repaint();
	}
	
	//pan the screen horizontally
	public void panHorizontal(float delta)
	{
		windowLeft += delta;
		windowRight += delta;
		calcVTM();
		repaint();
	}
	
	//pan the screen vertically
	public void panVertical(float delta)
	{
		windowTop += delta;
		windowBottom += delta;
		calcVTM();
		repaint();
	}
	
	//called automatically when the user pinches the screen
	//in simulator, assumes one finger is always at top left of screen
	//right click and move mouse towards or away from screen origin to simulate a pinching motion
	@Override
	public boolean pinch(float scale)
	{
		if (scale < 1.0)
			zoom(-0.05f);
		else if (scale > 1.0)
			zoom(0.05f);
		return true;
	}
	
	//called automatically when the user drags their pointer across the screen
	//pands the screen vertically or horizontally
	//in simulator, left click and move mouse
	@Override
	public void pointerDragged(int x, int y)
	{
		if (prevPointerLoc.getX() < x)
			panHorizontal(5);
		else if (prevPointerLoc.getX() > x)
			panHorizontal(-5);
		
		if (prevPointerLoc.getY() < y)
			panVertical(5);
		else if (prevPointerLoc.getY() > y)
			panVertical(-5);
		
		prevPointerLoc.setX(x);
		prevPointerLoc.setY(y);
	}
	
	
	
	//***********************************************************************************************//
    //                                     	   private methods                                       //
    //***********************************************************************************************//
	//calculate the viewing transformation matrix (VTM)
	private void calcVTM()
	{
		float windowHeight = windowTop - windowBottom;
		float windowWidth = windowRight - windowLeft;
		
		theVTM = Transform.makeIdentity();		//initialize to identity
		
		//transformations are applied in reverse order (most recent is applied first)
		
		//ND to display
		theVTM.translate(0.0f, getHeight());			//todo: check if getWdith() and getHeight() are correct here or if need to adjust use absolute/relative coords
		theVTM.scale(getWidth(), -1.0f * getHeight());
		
		//world to ND
		theVTM.scale(1.0f / windowWidth, 1.0f / windowHeight);
		theVTM.translate(-1.0f * windowLeft, -1.0f * windowBottom);
		
		//scale by 1/2 to undo setting the world window size to half of the actual size
		theVTM.scale(0.5f, 0.5f);
	}
}