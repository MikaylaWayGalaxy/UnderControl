package com.mycompany.a4;

import com.codename1.charts.models.Point;
import java.util.ArrayList;
import java.util.Observable;
import java.util.Random;

//***************************************************************************************************//
// Models the game world. Holds the game objects. Handles collision detection, sound, and movement.  //
// Model of MVC architecture.																		 //
// Made in A1, updated in A2, A3, and A4.															 //
//***************************************************************************************************//
public class GameWorld extends Observable
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	private int width;
	private int height;
	private int clock;
	private int lives;
	private int numberFlags;
	private GameObjectCollection objects;
	private ArrayList<GameObject> collidingObjects;	//added in A3, used to handle collisions
	private boolean sound;
	private boolean paused;
	private boolean reposition;
	private Sound flagSound;
	private Sound foodSound;
	private Sound damageSound;
	private BGSound backgroundSound;

	
	
	//***********************************************************************************************//
    //                                        	  constructor                                        //
    //***********************************************************************************************//
	public GameWorld()
	{
		width = 1000;							//initialize size to 1000x1000, use setSize to change
		height = 1000;
		clock = 0;
		lives = 3;
		numberFlags = 0;
		objects = new GameObjectCollection();
		collidingObjects = new ArrayList<>();
		sound = false;
		reposition = false;
	}
	
	
	
	//***********************************************************************************************//
    //                                   basic accessors and mutators                                //
    //***********************************************************************************************//
	//accessors (doesn't update data, don't notify observers)
	public int getWidth() { return width; }
	public int getHeight() { return height; }
	public int getClock() { return clock; }
	public int getLives() { return lives; }
	public int getNumberFlags() { return numberFlags; }
	public boolean getSound() { return sound; }
	public boolean getReposition() { return reposition; }
	public boolean getPaused() { return paused; }
	
	//mutators(changes data, notify observers)
	public void setSize(int width, int height)
	{
		this.width = width;
		this.height = height;
		setChanged();
		notifyObservers();
	}
	public void setLives(int lives, boolean notify)		//when restarting game, want to change lives without notifying observer and causing another check
	{
		this.lives = lives;
		if (notify)
		{
			setChanged();
			notifyObservers();
		}
	}
	public void setSound(boolean sound)
	{
		this.sound = sound;
		setChanged();
		notifyObservers();
	}
	public void toggleSound()
	{
		sound = !sound;
		setChanged();
		notifyObservers();
	}
	public void setPaused(boolean paused)			//todo: consider adding a safety feature that only allows Game to run this function
	{
		this.paused = paused;
		setChanged();
		notifyObservers();
	}
	public void setReposition(boolean reposition)
	{
		this.reposition = reposition;
		setChanged();
		notifyObservers();
	}
	
	//get an iterator to access game objects
	//WARNING: gives caller direct access to game objects
	public GameObjectIterator objectIterator()
	{
		return objects.getIterator();
	}
	
	
	
	//***********************************************************************************************//
    //                               	     game control methods           	                     //
    //***********************************************************************************************//
	//initialize game world
	public void init()
	{
		Random rng = new Random();			//random number generator, used to randomize initial state
		
		//clear object list in case game is restarted
		objects.clear();
		
		//create flags
		numberFlags = 0;
		int numberFlagsToMake = rng.nextInt(5) + 5;	//random integer between 5-9
		addFlag();									//create 1st flag separately to save location for ant and and ensure it appears in the bottom half of the map
		Flag firstFlag = (Flag)objects.getIterator().getNext();
		if (firstFlag.getLocation().getY() > getHeight() / 2)
		{
			Point lowerLoc = new Point(firstFlag.getLocation().getX(), firstFlag.getLocation().getY() - getHeight() / 2.0f);	//move down by half the map size
			firstFlag.setSelected(true);			//set selected to enable movement
			firstFlag.setLocation(lowerLoc);		//move the flag to the lower location
			firstFlag.setSelected(false);			//reset to unselected
		}
		for (int i = 1; i < numberFlagsToMake; i++)	//create the rest of the flags
			addFlag();
		
		//create food stations
		int numberFoodStations = rng.nextInt(3) + 2; //random integer between 2-4
		for (int i = 0; i < numberFoodStations; i++)
			addFoodStation();
		
		//create ant and move to 1st flag
		Ant.getInstance().setLocation(firstFlag.getLocation());	//getInstance creates the ant if it doesn't already exist
		objects.add(Ant.getInstance());
		
		//create spiders
		Spider.setMaxWidth(getWidth());			//set border size for all spiders, assumes setSize has already been run
		Spider.setMaxHeight(getHeight());
		int numberSpiders = rng.nextInt(3) + 2; //random integer between 2-4
		for (int i = 0; i < numberSpiders; i++)
			addSpider();
		
		//initializing changes data, notify all observers
		setChanged();
		notifyObservers();
	}
	
	//use if life is lost, restarts game
	public void restartGame()
	{
		Ant.getInstance().respawn();	//resets the ant's health and food, sets ant to alive again
		lives--;
		clock = 0;
		reposition = false;
		init();
	}
	
	//if ant has reached all flags, game is won
	public boolean gameWon()
	{
		return (Ant.getInstance().getLastFlagReached() == numberFlags);
	}
	
	//pass time by 1 tick
	//keybinding: t (does nothing in A3+)
	public void tick(int elapsedms)
	{
		//move ant first, then update food
		Ant.getInstance().move(elapsedms);
		Ant.getInstance().eatFood();
		
		//move all other movables
		GameObjectIterator iterator = objects.getIterator();
		while (iterator.hasNext())
		{
			GameObject current = iterator.getNext();
			if (current instanceof Movable && !(current instanceof Ant))
			{
				Movable mobile = (Movable)current;
				mobile.move(elapsedms);
			}
		}
		
		//check for collisions
		for (int i = collidingObjects.size() - 1; i >=0; i--)	//loop through colliding objects list, remove any if they're not still colliding with the ant, loop backwards to keep traversal stable if elements are removed
			if (!collidingObjects.get(i).collidesWith(Ant.getInstance()))
				collidingObjects.remove(i);						//remove in an ArrayList is O(n), makes operation O(n^2), replace with another data structure to optimize
		iterator = objects.getIterator();
		while (iterator.hasNext())								//loop over all objects
		{
			GameObject current = iterator.getNext();
			if (current instanceof Ant)							//skip if on the ant, don't want to check collision with itself
				continue;
			if (current.collidesWith(Ant.getInstance()) && !collidingObjects.contains(current))	//collision detected
			{
				current.handleCollision(Ant.getInstance());		//handle the collision
				collidingObjects.add(current);					//add it to the colliding objects list, prevents handling multiple times for a single collision
			}
		}
		
		//check if any shock waves should be despawned
		iterator = objects.getIterator();
		while (iterator.hasNext())
		{
			GameObject current = iterator.getNext();
			if (current instanceof ShockWave)
			{
				ShockWave sw = (ShockWave)current;
				if (sw.shouldDespawn())
				{
					objects.remove(sw);
					iterator = objects.getIterator();	//if object is removed, iterator becomes invalid, inefficient solultion resets the iterator, a better solution would be to update the iterator of the removal
				}
			}
				
		}
		
		//advance clock
		clock++;
		
		setChanged();
		notifyObservers();
	}
	
	//unselect all game objects, should be run when game is unpaused
	public void unselectAll()
	{
		GameObjectIterator it = objectIterator();
		while(it.hasNext())
		{
			GameObject current = it.getNext();
			if (current instanceof ISelectable)
				((ISelectable)current).setSelected(false);
		}
		setChanged();
		notifyObservers();
	}
	
	
	
	//***********************************************************************************************//
    //                               			update ant methods    	    	                     //
    //***********************************************************************************************//
	//increase speed of ant
	//keybinding: a
	public void accelerateAnt()
	{
		Ant.getInstance().accelerate();
		setChanged();
		notifyObservers();
	}
	
	//decrease speed of ant
	//keybinding: b
	public void brakeAnt()
	{
		Ant.getInstance().brake();
		setChanged();
		notifyObservers();
	}
	
	//rotate the heading of ant by 5 degrees left(counter clockwise)
	//keybinding: l
	public void turnLeft()
	{
		Ant.getInstance().rotateLeft();
		setChanged();
		notifyObservers();
	}
	
	//rotate the heading of ant by 5 degrees right(clockwise)
	//keybinding: r
	public void turnRight()
	{
		Ant.getInstance().rotateRight();
		setChanged();
		notifyObservers();
	}
	
	//add a random number to the ant's food consumption rate
	//keybinding: c
	public void randomizeFoodConsumption()
	{
		int current = Ant.getInstance().getFoodConsumption();					//current food consumption rate
		int change = new Random().nextInt(5) - 2;								//random int between -2 and 2
		int newRate = current + change;
		Ant.getInstance().setFoodConsumption( (newRate >= 1) ? newRate : 1 );	//if new rate is negative, set to 1 instead
		setChanged();
		notifyObservers();
	}
	
	
	
	//***********************************************************************************************//
    //                               		object creation methods    	    	                     //
    //***********************************************************************************************//
	//create a new flag and increment number of flags
	public void addFlag()
	{
		Random rng = new Random();
		float x = rng.nextFloat() * (float)(getWidth() - Flag.SIZE ) + Flag.SIZE / 2.0f;
		float y = rng.nextFloat() * (float)(getHeight() - Flag.SIZE) + Flag.SIZE / 2.0f;
		Flag newFlag = new Flag(new Point(x, y), ++numberFlags);
		newFlag.associateWithWorld(this);					//remove if a better way to handle collisions is added
		objects.add(newFlag);
		
		//notify observers, except for the 1st flag (would cause an invalid game over)
		if (!gameWon())
		{
			setChanged();
			notifyObservers();
		}
	}
	
	//spawn a new food station
	//keybinding: f (part 2)
	public void addFoodStation()
	{
		Random rng = new Random();
		
		//get a random capacity
		//int capacity = (rng.nextInt(6) + 5) * 5;			//random int between 25-50, always divisible by 5
		int capacity = FoodStation.randomCapacity();
		int size = FoodStation.sizeFromCapacity(capacity);	//calculate object's size once created
		
		//random floats between size/2 -> (width or height) - size/2 (keeps object inside world border)
		float x = rng.nextFloat() * (float)(getWidth() - size) + size / 2.0f;
		float y = rng.nextFloat() * (float)(getHeight() - size) + size / 2.0f;
		
		FoodStation newFoodStation = new FoodStation(new Point(x, y), capacity);
		newFoodStation.associateWithWorld(this);			//remove if a better way to handle collisions is added
			
		//add to object collection
		objects.add(newFoodStation);
		
		setChanged();
		notifyObservers();
	}
	
	//spawn a new spider at a random location
	public void addSpider()
	{
		Random rng = new Random();
		
		//create spider
		float x = rng.nextFloat() * (float)(getWidth());		//random float between 0.0 and width of world
		float y = rng.nextFloat() * (float)(getHeight());		//random float between 0.0 and height of world
		Spider current = new Spider(new Point(x, y));
			
		//adjust spider location if they are past the world border
		if (current.getLocation().getX() <= current.getSize() / 2.0f)			//check x
			current.setLocation(new Point(x + current.getSize() / 2.0f, y));
		else if (current.getLocation().getX() >= (float)getWidth() -  current.getSize() / 2.0f)
			current.setLocation(new Point(x - current.getSize() / 2.0f, y));
		if (current.getLocation().getY() <= current.getSize() / 2.0f)			//check y
			current.setLocation(new Point(x, y + current.getSize() / 2.0f));
		else if (current.getLocation().getY() >= (float)getHeight() -  current.getSize() / 2.0f)
			current.setLocation(new Point(x, y - current.getSize() / 2.0f));
			
		current.associateWithWorld(this);			//remove if a better way to handle collisions is added
		
		//add spider to object collection
		objects.add(current);
			
		//setChanged();
		//notifyObservers();
	}
	
	
	
	//***********************************************************************************************//
    //                               	 object collision methods    	    	                     //
    //***********************************************************************************************//
	//run when the ant touches the nth flag
	//keybinding: 1-9 (does nothing in A2+)
	public void touchFlag(int n)
	{
		if (Ant.getInstance().getLastFlagReached() + 1 == n)
		{
			Ant.getInstance().incrementFlagCounter();
			if (sound)
				flagSound.play();
		}
		setChanged();
		notifyObservers();
	}
	
	//eats the food at a particular food station, use location to identify
	//returns whether a food station was successfully eaten
	public boolean touchFoodStationAt(Point location)
	{
		GameObjectIterator iterator = objects.getIterator();
		while(iterator.hasNext())
		{
			GameObject current = iterator.getNext();
			if (current instanceof FoodStation)
			{
				FoodStation station = (FoodStation)current;
				if (station.getLocation().getX() == location.getX() && station.getLocation().getY() == location.getY() && station.getCapacity() != 0)	//a better method may exist, small variances in location may result in food not being eaten
				{
					Ant.getInstance().setFoodLevel(Ant.getInstance().getFoodLevel() + station.getCapacity());
					station.eat();
					if (sound)
						foodSound.play();
					
					//if found, world was changed -> notify observers
					setChanged();
					notifyObservers();
					return true;
				}
			}
		}
		return false;
	}

	//run when the ant collides with a spider
	//keybinding: g (does nothing in A3+)
	public void collideSpider()
	{
		Ant.getInstance().damage();
		objects.add(new ShockWave(Ant.getInstance().getLocation(), getWidth()));
		if (sound)
			damageSound.play();
		setChanged();
		notifyObservers();
	}
	
	
	
	//***********************************************************************************************//
    //                               			 sound methods   	 	  	  	                     //
    //***********************************************************************************************//
	public void createSounds()
	{
		flagSound = new Sound("flag.wav");
		damageSound = new Sound("damage.wav");
		foodSound = new Sound("food.wav");
		backgroundSound = new BGSound("humming.wav");
	}
	
	public void startMusic()
	{
		if (backgroundSound != null)
			backgroundSound.play();
	}
	
	public void stopMusic()
	{
		if (backgroundSound != null)
			backgroundSound.pause();
	}
	
	
	
	//***********************************************************************************************//
    //                               		 console output methods    	  	  	                     //
    //***********************************************************************************************//
	//print the game state to the console
	//unused in A2+
	//old keybinding: d (does nothing in A2+)
	public void displayState()
	{
		//get ant data
		int highestFlag = Ant.getInstance().getLastFlagReached();
		int antFood = Ant.getInstance().getFoodLevel();
		int antHealth = Ant.getInstance().getHealthLevel();
	
		//print to console
		System.out.println("Lives remaining:\t" + lives);
		System.out.println("Elapsed time:\t\t" + clock);
		System.out.println("Flag reached:\t\t" + highestFlag);
		System.out.println("Food remaining:\t\t" + antFood);
		System.out.println("Player health:\t\t" + antHealth);	
	}
	
	//print the map data to the console
	//printed after every update
	//old keybinding: m (does nothing in A2+)
	public void map()
	{
		GameObjectIterator iterator = objects.getIterator();
		while (iterator.hasNext())
		{
			GameObject current = iterator.getNext();
			System.out.println(current.toString());
		}
		System.out.println();		//extra line to separate repeated calls
	}
	
	
	
	//***********************************************************************************************//
    //                                        static functions                                       //
    //***********************************************************************************************//
	//returns a string representing a float rounded to the neared tenth
	public static String round(float number)
	{
		return String.valueOf(Math.round(number * 10.0f)/10.0f);
	}	
}