package com.mycompany.a4;

import java.util.Observable;
import java.util.Observer;
import com.codename1.ui.Container;
import com.codename1.ui.Label;
import com.codename1.ui.layouts.FlowLayout;

//***************************************************************************************************//
// Container that displays info about the game state. Observes game world to keep data up to date.	 //
// Made in A2, updated in A3.																		 //
//***************************************************************************************************//
public class ScoreView extends Container implements Observer
{
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	public ScoreView()
	{
		setLayout(new FlowLayout(Container.CENTER));
		
		Label label = new Label("Time: ?");
		add(label);
		label = new Label("Lives: ?");
		add(label);
		label = new Label("Last flag: ?");
		add(label);
		label = new Label("Food: ?");
		add(label);
		label = new Label("Health: ?");
		add(label);
		label = new Label("Sound: ?");
		add(label);
	}

	
	
	//***********************************************************************************************//
    //                                     	    public methods                                       //
    //***********************************************************************************************//
	@Override
	public void update(Observable ob, Object arg)
	{
		if (ob instanceof GameWorld)
		{
			GameWorld world = (GameWorld)ob;
			
			//get all the labels and update their info
			((Label)getComponentAt(0)).setText("Time: " + world.getClock());
			((Label)getComponentAt(1)).setText("Lives: " + world.getLives());
			((Label)getComponentAt(2)).setText("Last flag: " + Ant.getInstance().getLastFlagReached());
			((Label)getComponentAt(3)).setText("Food: " + Ant.getInstance().getFoodLevel());
			((Label)getComponentAt(4)).setText("Health: " + Ant.getInstance().getHealthLevel());
			((Label)getComponentAt(5)).setText("Sound: " + (world.getSound() ? "ON" : "OFF"));
			
			revalidate();		//update display
		}
	}
}