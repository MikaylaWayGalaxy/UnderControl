package com.mycompany.a4;

//***************************************************************************************************//
// Interface for an iterator of a collection of objects.											 //
// Made in A2.																						 //
//***************************************************************************************************//																						 //
public interface IIterator<T>
{
	public abstract boolean hasNext();
	public abstract T getNext();
}
