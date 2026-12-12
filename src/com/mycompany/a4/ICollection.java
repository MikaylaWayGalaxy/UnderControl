package com.mycompany.a4;

//***************************************************************************************************//
// Interface for a collection of objects. Uses an iterator get access the collection.				 //
// Made in A2.																						 //
//***************************************************************************************************//
public interface ICollection<T>
{
	public abstract void add(T element);
	public abstract IIterator getIterator();
}
