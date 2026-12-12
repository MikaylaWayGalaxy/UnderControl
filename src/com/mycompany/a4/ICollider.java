package com.mycompany.a4;

//***************************************************************************************************//
// Interface for an object with collision															 //
// Made in A3.																						 //
//***************************************************************************************************//
public interface ICollider
{
	boolean collidesWith(GameObject otherObject);	//should return true if the objects are colliding
	void handleCollision(GameObject otherObject);	//defines what to do when objects are colliding
}