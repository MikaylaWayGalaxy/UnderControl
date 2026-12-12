package com.mycompany.a4;

import java.util.ArrayList;

//***************************************************************************************************//
// Iterator for a collection of game objects.														 //
// Made in A2.																						 //
//***************************************************************************************************//
public class GameObjectIterator implements IIterator<GameObject>
{
	//***********************************************************************************************//
    //                                    		    fields   	                                     //
    //***********************************************************************************************//
	private ArrayList<GameObject> collection;
	private int index;
	
	
	
	//***********************************************************************************************//
    //                                     	    public methods                                       //
    //***********************************************************************************************//
	//constructor, takes in a reference to the ArrayList being traversed
	public GameObjectIterator(ArrayList<GameObject> collection)				//take in Collection instead of ArrayList?
	{
		//this.collection = (ArrayList<GameObject>)collection;
		this.collection = collection;		//copies ArrayList reference to the iterator, doesn't copy data
		index = 0;							//initialize index to beginning of list
	}
	
	//returns true if the iterator has more elements to process
	public boolean hasNext()
	{
		return index < collection.size();
	}
	
	//get the next element in the collection
	public GameObject getNext()
	{
		return collection.get(index++);
	}
	//todo: throw exception if out of bounds
}