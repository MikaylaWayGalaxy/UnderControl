package com.mycompany.a4;

import java.util.ArrayList;

//***************************************************************************************************//
// Collection of game objects. Use an iterator to access elements.									 //
// Made in A2, updated in A4.																		 //
//***************************************************************************************************//
public class GameObjectCollection implements ICollection<GameObject>
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	private ArrayList<GameObject> collection;
	
	
	
	//***********************************************************************************************//
    //                                     	    public methods                                       //
    //***********************************************************************************************//
	//constructor
	public GameObjectCollection()
	{
		collection = new ArrayList<>();
	}
	
	//add an element to the collection
	public void add(GameObject element)
	{
		collection.add(element);
	}
	
	//remove a target element from the collection
	//WARNING: any old iterators will become invalid when this is called
	public void remove(GameObject target)
	{
		collection.remove(target);
	}
	
	//clear the collection
	public void clear()
	{
		collection.clear();
	}
	
	//get an iterator to access the collection
	public GameObjectIterator getIterator()
	{
		return new GameObjectIterator(collection);
	}
}