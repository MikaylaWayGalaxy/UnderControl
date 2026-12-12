package com.mycompany.a4;

import java.io.InputStream;
import com.codename1.media.Media;
import com.codename1.media.MediaManager;
import com.codename1.ui.Display;

//***************************************************************************************************//
// Deals with playing sound files in codename1. Simply create an object and run play.				 //
// Plays sound on loop until pause is run.															 //
// Made in A3.																						 //
//***************************************************************************************************//
public class BGSound implements Runnable
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	private Media media;
	
	
	
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	public BGSound(String filename)
	{
		//make sure show() has been called
		if (Display.getInstance().getCurrent() == null)
		{
			System.out.println("ERROR: A form's show method must be called before creating a sound object.");
			System.exit(1);
		}
		
		//create input stream from provided filename
		int errorCounter = 0;
		while(media == null)		//loops until successfully created or until attempted 10 times
		{
			try
			{
				InputStream is = Display.getInstance().getResourceAsStream(getClass(), "/" + filename);
				media = MediaManager.createMedia(is, "audio/wav", this);
			} catch(Exception e)
			{
				System.out.println("Error in sound constructor, trying again");
				e.printStackTrace();
				if (++errorCounter >= 10)
				{
					System.out.println("Too many attempts, exiting program.");
					System.exit(1);
				}
			}
		}
	}
	
	
	
	//***********************************************************************************************//
    //                                     	    public methods                                       //
    //***********************************************************************************************//
	//restarts the time and plays the sound again
	@Override
	public void run()
	{
		media.setTime(0);
		media.play();
	}
	
	//plays the sound
	public void play()
	{
		media.play();
	}
	
	//pauses the sound, call play to start again at the same position
	public void pause()
	{
		media.pause();
	}
}