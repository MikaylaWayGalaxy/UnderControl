package com.mycompany.a4;

import com.codename1.charts.models.Point;
import com.codename1.ui.Graphics;

//***************************************************************************************************//
// Interface for a selectable object.																 //
// Made in A3, updated in A4.																		 //
//***************************************************************************************************//
public interface ISelectable
{
	public void setSelected(boolean b);
	public boolean isSelected();
	//public boolean contains(Point pointerPosRelPrnt, Point componentPosRelPrnt);		//old signature for A3
	public boolean contains(float worldX, float worldY);								//new version for A4
	public void draw(Graphics g, Point componentPosRelPrnt, Point componentAbsPos);
}