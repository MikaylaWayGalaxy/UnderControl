package com.mycompany.a4;

import com.codename1.charts.models.Point;
import com.codename1.ui.Graphics;

//***************************************************************************************************//
// A drawable, multi-shape object that depicts an ant. Use moveLegs() to update dynamically.		 //
// Made in A4.																						 //
//***************************************************************************************************//
public class AntDrawing implements IDrawable
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	private Circle body;
	private Triangle head;
	private Rectangle[] legs;
	private int size;
	private byte stage;				//current stage in the leg animation
	private byte numStages;			//number of stages before the animation repeats
	
	
	
	//***********************************************************************************************//
    //                                      	 constructor                                         //
    //***********************************************************************************************//
	public AntDrawing(int size)
	{
		this.size = size;
		
		body = new Circle(size / 2);
		body.scale(0.3f, 0.75f);
		
		head = new Triangle(size, size);
		head.scale(0.35f, -0.2f);
		head.translate(0.0f, size * 0.4f);
		
		legs = new Rectangle[6];
		for (int i = 0; i < legs.length; i++)
		{
			legs[i] = new Rectangle(size * 0.05f, size);
			legs[i].translate(0.0f, size * 0.1f);
		}
		legs[0].rotate((float)Math.PI / 2.0f + (float)Math.PI / 6.0f);
		legs[1].rotate((float)Math.PI / 2.0f);
		legs[2].rotate((float)Math.PI / 2.0f - (float)Math.PI / 6.0f);
		legs[3].rotate(-(float)Math.PI / 2.0f + (float)Math.PI / 6.0f);
		legs[4].rotate(-(float)Math.PI / 2.0f);
		legs[5].rotate(-(float)Math.PI / 2.0f - (float)Math.PI / 6.0f);
		
		stage = 0;
		numStages = 8;
	}

	
	
	//***********************************************************************************************//
    //                                          public methods                                       //
    //***********************************************************************************************//
	//draw the ant as a body, head, and 6 legs
	@Override
	public void draw(Graphics g, Point pCmpRelPrnt, Point pCmpAbs)
	{
		body.draw(g, pCmpRelPrnt, pCmpAbs);
		for (int i = 0; i < legs.length; i++)
			legs[i].draw(g, pCmpRelPrnt, pCmpAbs);
		head.draw(g, pCmpRelPrnt, pCmpAbs);
	}
	
	//call periodically to make the legs move
	//move legs: forward -> center -> back -> center
	//alternates between even and odd indices to simulate appearance of walking
	public void moveLegs()
	{
		float angle = (float)Math.PI / 24.0f;		//angle to rotate the legs
		if (stage >= 2 && stage <= 5)				//stages 2-5 move the legs backward rather than forward
			angle = -angle;
		for (int i = stage % 2; i < 6; i += 2)		//rotate all the even or odd legs
			legs[i].rotate(angle);
		stage = (byte)((stage + 1) % numStages);	//update stage counter
	}
}