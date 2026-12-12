package com.mycompany.a4;

import com.codename1.ui.Component;

//***************************************************************************************************//
// Invisible component that pauses the game when initialized and returns the game to its original 	 //
// state when deinitialized.																		 //
// Side menu doesn't have a great way to check when opened or closed. Add to side menu to pause when //
// opened and resume when closed.																	 //
// Made in A3.																						 //
//***************************************************************************************************//
public class InvisiblePauser extends Component
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	private Game target;						//Game handles pausing and unpausing, need reference to use its functions
	private boolean wasPaused;					//holds the original state so it can be restored
	
	
	
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	public InvisiblePauser(Game target)
	{
		this.target = target;
		setHidden(true);						//make component invisible
	}

	
	
	//***********************************************************************************************//
    //                                     	    public methods                                       //
    //***********************************************************************************************//
	//when component is initialized, pause game
	@Override
	protected void initComponent()
	{
		super.initComponent();
		wasPaused = target.getPaused();			//get the state before pausing
		target.pause();
	}
	
	//when component is deinitialized, return game to original state
	@Override
	protected void deinitialize()
	{
		super.deinitialize();
		if (!wasPaused)
			target.play();
	}
}