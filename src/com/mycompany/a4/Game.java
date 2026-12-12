package com.mycompany.a4;

import com.codename1.ui.Form;
import com.codename1.ui.Toolbar;
import com.codename1.ui.layouts.*;
import com.codename1.ui.CheckBox;
import com.codename1.ui.Command;
import com.codename1.ui.Component;
import com.codename1.ui.Container;
import com.codename1.ui.Display;
import com.codename1.ui.util.UITimer;
import java.util.HashMap;

//***************************************************************************************************//
// Create an instance of this class to start the game. Handles the UI and the timer.				 //
// Controller of MVC architecture.																	 // 
// Made in A1, updated in A2 and A3																	 //
//***************************************************************************************************//
public class Game extends Form implements Runnable
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	private GameWorld world;
	private MapView map;
	private ScoreView score;
	private GameOverChecker gameOver;
	private UITimer timer;
	private int timems;							//timer delay in milliseconds (ms not Ms, don't capitalize)
	private boolean paused;
	private HashMap<String, Command> commands;
	
	
	
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	public Game()
	{	
		//instantiate world and views
		world = new GameWorld();
		map = new MapView();
		score = new ScoreView();
		
		//register views to world
		world.addObserver(map);
		world.addObserver(score);
		
		//register game over checker
		gameOver = new GameOverChecker(this);
		world.addObserver(gameOver);
		
		//store all commands in a hashmap, use name as key, allows accessing outside of constructor
		commands = new HashMap<>();
		
		//commands from A2
		commands.put("about", new CmdAbout());
		commands.put("accelerate", new CmdAccelerate(world));
		commands.put("brake", new CmdBrake(world));
		commands.put("exit", new CmdExit());
		commands.put("help", new CmdHelp());
		commands.put("left", new CmdLeft(world));
		commands.put("food rate", new CmdRandomizeFoodRate(world));
		commands.put("right", new CmdRight(world));
		commands.put("sound", new CmdToggleSound(world));
		//tick, collide with spider, and collide with food station commands have been removed in A3
		
		//commands new to A3
		commands.put("play", new CmdPlay(this));
		commands.put("pause", new CmdPause(this));
		commands.put("position", new Position(world));		//different naming scheme than the rest of the commands due to A3's requirements.
		commands.put("restart", new CmdRestart(world));
		
		//add toolbar
		Toolbar tool = new Toolbar();
		setToolbar(tool);
		tool.setTitle("Under Control");
		
		//add commands to side menu and help button to right of toolbar
		tool.addComponentToSideMenu(new InvisiblePauser(this));	//invisible component that pauses game when side menu is opened
		tool.addCommandToLeftSideMenu(commands.get("about"));
		CheckBox soundCheckBox = new CheckBox("Sound: ");		//sound uses a check box rather than a button
		soundCheckBox.setCommand(commands.get("sound"));
		soundCheckBox.setUIID("SideCommand");					//sets the style of the checkbox to match the rest of the side menu commands
		tool.addComponentToSideMenu(soundCheckBox);
		tool.addCommandToLeftSideMenu(commands.get("restart"));
		tool.addCommandToLeftSideMenu(commands.get("exit"));
		tool.addCommandToRightBar(commands.get("help"));
		//No accelerate button here in A3. Game is always paused when side menu opens and accelerate should only be active when game is unpaused.
	
		//set layout and start adding components
		setLayout(new BorderLayout());
		
		//north and center are the views
		add(BorderLayout.NORTH, score);
		add(BorderLayout.CENTER, map);
		
		//stylized button used to populate containers
		StylizedButton button;
		
		//west
		Container west = new Container(new BoxLayout(BoxLayout.Y_AXIS));
		button = new StylizedButton("Accelerate");
		button.setCommand(commands.get("accelerate"));
		button.getAllStyles().setMargin(Component.TOP, 50);	//add some space above the first button
		west.add(button);
		button = new StylizedButton("Left");
		button.setCommand(commands.get("left"));
		west.add(button);
		add(BorderLayout.WEST, west);
		
		//east
		Container east = new Container(new BoxLayout(BoxLayout.Y_AXIS));
		button = new StylizedButton("Brake");
		button.setCommand(commands.get("brake"));
		button.getAllStyles().setMargin(Component.TOP, 50);	//add some space above the first button
		east.add(button);
		button = new StylizedButton("Right");
		button.setCommand(commands.get("right"));
		east.add(button);
		add(BorderLayout.EAST, east);
		
		//south
		Container south = new Container(new FlowLayout(Container.CENTER));
		button = new StylizedButton("Position");
		button.setCommand(commands.get("position"));
		south.add(button);
		button = new StylizedButton("Pause");
		button.setCommand(commands.get("pause"));
		south.add(button);
		button = new StylizedButton("Play");
		button.setCommand(commands.get("play"));
		south.add(button);
		add(BorderLayout.SOUTH, south);
		
		//set gameworld size and initialize
		revalidate();									//updates size of center to be correct values rather than 0
		world.setSize(map.getWidth(), map.getHeight());	//get the size of the map and update world
		world.init();									//init updates observers
		
		map.setupWorldWindow();
		
		//create timer object here and define the delay to use
		//schedule occurs inside play()
		timer = new UITimer(this);
		timems = 20;									//define the timer delay in milliseconds (milliseconds is ms not Ms, don't capitalize)
		
		//make game visible
		show();
		
		//create sound and start game (calls init() below)
		//use a runnable class so that callSerially() can fix a race condition issue I was having
		Display.getInstance().callSerially(new StartGameRunnable(this));
	}
	
	
	
	//***********************************************************************************************//
    //                                          timer methods                                        //
    //***********************************************************************************************//
	//finishes initializing the game
	public void init()
	{	
		//create the sound objects
		world.createSounds();
		revalidate();
		
		//start the game in an unpaused state
		play();
	}
	
	//this function is executed when the timer completes a period
	@Override
	public void run()
	{
		Ant.getInstance().updateDrawing();
		world.tick(timems);
	}
	
	//game play is started or resumed
	public void play()
	{
		setPaused(false);
		world.unselectAll();
		playMode();
		if (world.getSound())
			world.startMusic();
		timer.schedule(timems, true, this);
	}
	
	//pause the game
	public void pause()
	{
		setPaused(true);
		pauseMode();
		world.stopMusic();
		timer.cancel();
	}
	
	//returns if the game is paused
	public boolean getPaused()
	{
		return paused;
	}
	
	//sets the paused attribute of Game and GameWorld
	public void setPaused(boolean paused)
	{
		this.paused = paused;
		world.setPaused(paused);
	}
	
	

	//***********************************************************************************************//
    //                                        game mode methods                                      //
    //***********************************************************************************************//
	//set game to play mode
	private void playMode()
	{
		//commands
		commands.get("accelerate").setEnabled(true);		//enable movement commands
		commands.get("brake").setEnabled(true);
		commands.get("left").setEnabled(true);
		commands.get("right").setEnabled(true);
		commands.get("position").setEnabled(false);			//disable repositioning command
		
		//keybindings
		addKeyListener('a', commands.get("accelerate"));
		addKeyListener('b', commands.get("brake"));
		addKeyListener('l', commands.get("left"));
		addKeyListener('r', commands.get("right"));
		addKeyListener('c', commands.get("food rate"));
		
		//enable or disable buttons in the different regions
		BorderLayout layout = (BorderLayout)getLayout();
		StylizedButton button;
		Container west = (Container)layout.getWest();		//west: enable all buttons
		for (int i = 0; i < west.getComponentCount(); i++)
			if (west.getComponentAt(i) instanceof StylizedButton)
				((StylizedButton)west.getComponentAt(i)).setEnabled(true);
		Container east = (Container)layout.getEast();		//east: enable all buttons
		for (int i = 0; i < east.getComponentCount(); i++)
			if (east.getComponentAt(i) instanceof StylizedButton)
				((StylizedButton)east.getComponentAt(i)).setEnabled(true);
		Container south = (Container)layout.getSouth();
		for (int i = 0; i < south.getComponentCount(); i++)	//south: enable pause, disable position and play
		{
			if (south.getComponentAt(i) instanceof StylizedButton)
			{
				button = (StylizedButton)south.getComponentAt(i);
				if (button.getCommand().equals(commands.get("position")))
					button.setEnabled(false);
				else if (button.getCommand().equals(commands.get("pause")))
					button.setEnabled(true);
				else if (button.getCommand().equals(commands.get("play")))
					button.setEnabled(false);
			}
		}
		
		//tell form that something changed
		revalidate();
	}
	
	//set game to pause mode
	private void pauseMode()
	{
		//commands
		commands.get("accelerate").setEnabled(false);		//disable movement commands
		commands.get("brake").setEnabled(false);
		commands.get("left").setEnabled(false);
		commands.get("right").setEnabled(false);
		commands.get("position").setEnabled(true);			//enable repositioning command
		
		//keybindings
		removeKeyListener('a', commands.get("accelerate"));
		removeKeyListener('b', commands.get("brake"));
		removeKeyListener('l', commands.get("left"));
		removeKeyListener('r', commands.get("right"));
		removeKeyListener('c', commands.get("food rate"));
		
		//enable or disable buttons in the different regions
		BorderLayout layout = (BorderLayout)getLayout();
		StylizedButton button;
		Container west = (Container)layout.getWest();		//west: disable all buttons
		for (int i = 0; i < west.getComponentCount(); i++)
			if (west.getComponentAt(i) instanceof StylizedButton)
				((StylizedButton)west.getComponentAt(i)).setEnabled(false);
		Container east = (Container)layout.getEast();		//east: disable all buttons
		for (int i = 0; i < east.getComponentCount(); i++)
			if (east.getComponentAt(i) instanceof StylizedButton)
				((StylizedButton)east.getComponentAt(i)).setEnabled(false);
		Container south = (Container)layout.getSouth();		//south: enable position and play, disable pause
		for (int i = 0; i < south.getComponentCount(); i++)
		{
			if (south.getComponentAt(i) instanceof StylizedButton)
			{
				button = (StylizedButton)south.getComponentAt(i);
				if (button.getCommand().equals(commands.get("position")))
					button.setEnabled(true);
				else if (button.getCommand().equals(commands.get("pause")))
					button.setEnabled(false);
				else if (button.getCommand().equals(commands.get("play")))
					button.setEnabled(true);
			}
		}
		
		//tell form that something changed
		revalidate();
	}
}