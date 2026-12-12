package com.mycompany.a4;

import com.codename1.ui.Graphics;
import com.codename1.charts.models.Point;

//***************************************************************************************************//
// Interface for a drawable object.																	 //
// Made in A3, updated in A4.																		 //
//***************************************************************************************************//
public interface IDrawable
{
	//pCmpRelPrnt: component's location relative to its parent
	//pCmpAbs: components absolute location on the screen (need for transformations)
	void draw(Graphics g, Point pCmpRelPrnt, Point pCmpAbs);
}