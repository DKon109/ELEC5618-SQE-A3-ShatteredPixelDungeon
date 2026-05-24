/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2024 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.badlogic.gdx.Input;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.watabou.input.ControllerHandler;
import com.watabou.input.GameAction;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Signal;

import java.util.ArrayList;

public class Button extends Component {

	public static float longClick = 0.5f;
	
	protected PointerArea hotArea;
	protected Tooltip hoverTip;

	//only one button should be pressed at a time
	protected static Button pressedButton;
	protected float pressTime;
	protected boolean clickReady;

	private static final ArrayList<Button> buttons = new ArrayList<>();
	private static Button focusedButton;

	@Override
	protected void createChildren() {
		buttons.add(this);

		hotArea = new PointerArea( 0, 0, 0, 0 ) {
			@Override
			protected void onPointerDown( PointerEvent event ) {
				focus(Button.this);
				pressedButton = Button.this;
				pressTime = 0;
				clickReady = true;
				Button.this.onPointerDown();
			}
			@Override
			protected void onPointerUp( PointerEvent event ) {
				if (pressedButton == Button.this){
					pressedButton = null;
				} else {
					//cancel any potential click, only one button can be activated at a time
					clickReady = false;
				}
				Button.this.onPointerUp();
			}
			@Override
			protected void onClick( PointerEvent event ) {
				if (clickReady) {
					killTooltip();
					switch (event.button){
						case PointerEvent.LEFT: default:
							Button.this.onClick();
							break;
						case PointerEvent.RIGHT:
							Button.this.onRightClick();
							break;
						case PointerEvent.MIDDLE:
							Button.this.onMiddleClick();
							break;
					}

				}
			}

			@Override
			protected void onHoverStart(PointerEvent event) {
				String text = hoverText();
				if (text != null){
					int key = 0;
					if (keyAction() != null){
						key = KeyBindings.getFirstKeyForAction(keyAction(), ControllerHandler.controllerActive);
					}

					if (key == 0 && secondaryTooltipAction() != null){
						key = KeyBindings.getFirstKeyForAction(secondaryTooltipAction(), ControllerHandler.controllerActive);
					}

					if (key != 0){
						text += " _(" + KeyBindings.getKeyName(key) + ")_";
					}
					hoverTip = new Tooltip(Button.this, text, 80);
					Button.this.parent.addToFront(hoverTip);
					hoverTip.camera = camera();
					alignTooltip(hoverTip);
				}
			}

			@Override
			protected void onHoverEnd(PointerEvent event) {
				killTooltip();
			}
		};
		add( hotArea );
		
		KeyEvent.addKeyListener( keyListener = new Signal.Listener<KeyEvent>() {
			@Override
			public boolean onSignal ( KeyEvent event ) {
				if (handleKeyboardNavigation(event)){
					return true;
				}

				if ( active && KeyBindings.getActionForKey( event ) == keyAction()){
					if (event.pressed){
						focus(Button.this);
						pressedButton = Button.this;
						pressTime = 0;
						clickReady = true;
						Button.this.onPointerDown();
					} else {
						Button.this.onPointerUp();
						if (pressedButton == Button.this) {
							pressedButton = null;
							if (clickReady) onClick();
						}
					}
					return true;
				}
				return false;
			}
		});
	}
	
	private Signal.Listener<KeyEvent> keyListener;
	
	public GameAction keyAction(){
		return null;
	}

	private boolean handleKeyboardNavigation( KeyEvent event ){
		if (!event.pressed || !canDriveKeyboardNavigation()){
			return false;
		}

		switch (event.code){
			case Input.Keys.UP:
				return navigate(0, -1, this);
			case Input.Keys.DOWN:
				return navigate(0, 1, this);
			case Input.Keys.LEFT:
				return navigate(-1, 0, this);
			case Input.Keys.RIGHT:
				return navigate(1, 0, this);
			case Input.Keys.ENTER:
			case Input.Keys.NUMPAD_ENTER:
				Group root = navigationRoot();
				Button target = focusedButton != null && focusedButton.isKeyboardNavigable() && focusedButton.navigationRoot() == root
						? focusedButton
						: nearestInitialButton(root);
				if (target != null){
					focus(target);
					pressedButton = target;
					pressTime = 0;
					clickReady = true;
					target.onPointerDown();
					target.onPointerUp();
					target.onFocus(true);
					pressedButton = null;
					if (clickReady) target.onClick();
					return true;
				}
		}

		return false;
	}

	private boolean canDriveKeyboardNavigation(){
		if (!isKeyboardNavigable()){
			return false;
		}

		Group root = navigationRoot();
		return root instanceof Window
				|| !(ShatteredPixelDungeon.scene() instanceof GameScene)
				|| allowKeyboardNavigationInGameScene();
	}

	protected boolean isKeyboardNavigable(){
		return isActive() && isVisible() && width > 0 && height > 0;
	}

	protected boolean allowKeyboardNavigationInGameScene(){
		return false;
	}

	private Group navigationRoot(){
		Gizmo cur = this;
		while (cur.parent != null && cur.parent != ShatteredPixelDungeon.scene()){
			cur = cur.parent;
		}
		if (cur == this){
			return parent;
		} else {
			return cur instanceof Group ? (Group)cur : parent;
		}
	}

	private static boolean navigate( int dx, int dy, Button driver ){
		Group root = driver.navigationRoot();
		Button base = focusedButton != null && focusedButton.isKeyboardNavigable() && focusedButton.navigationRoot() == root
				? focusedButton
				: nearestInitialButton(root);

		if (base == null){
			return false;
		}

		Button next = null;
		float best = Float.MAX_VALUE;
		for (Button candidate : buttons){
			if (candidate == base || !candidate.isKeyboardNavigable() || candidate.navigationRoot() != root){
				continue;
			}

			float along = dx * (candidate.centerX() - base.centerX()) + dy * (candidate.centerY() - base.centerY());
			if (along <= 0){
				continue;
			}

			float across = dx == 0
					? Math.abs(candidate.centerX() - base.centerX())
					: Math.abs(candidate.centerY() - base.centerY());

			boolean aligned = dx == 0
					? rangesOverlap(candidate.left(), candidate.right(), base.left(), base.right())
					: rangesOverlap(candidate.top(), candidate.bottom(), base.top(), base.bottom());
			if (!aligned){
				continue;
			}

			float score = along * 1000 + across;
			if (score < best){
				best = score;
				next = candidate;
			}
		}

		focus(next != null ? next : base);
		return true;
	}

	private static boolean rangesOverlap( float aStart, float aEnd, float bStart, float bEnd ){
		return aStart < bEnd && bStart < aEnd;
	}

	private static Button nearestInitialButton( Group root ){
		Button bestButton = null;
		float best = Float.MAX_VALUE;
		for (Button candidate : buttons){
			if (!candidate.canDriveKeyboardNavigation() || candidate.navigationRoot() != root){
				continue;
			}

			float score = candidate.top() * 10000 + candidate.left();
			if (score < best){
				best = score;
				bestButton = candidate;
			}
		}
		return bestButton;
	}

	private static void focus( Button button ){
		if (button == focusedButton){
			return;
		}

		if (focusedButton != null){
			focusedButton.onFocus(false);
		}
		focusedButton = button;
		if (focusedButton != null){
			focusedButton.onFocus(true);
		}
	}

	protected boolean hasFocus(){
		return focusedButton == this;
	}

	public void requestKeyboardFocus(){
		focus(this);
	}

	//used in cases where the main key action isn't bound, but a secondary action can be used for the tooltip
	public GameAction secondaryTooltipAction(){
		return null;
	}

	@Override
	public void update() {
		super.update();
		
		hotArea.active = visible;
		
		if (pressedButton == this && (pressTime += Game.elapsed) >= longClick) {
			pressedButton = null;
			if (onLongClick()) {

				hotArea.reset();
				clickReady = false; //did a long click, can't do a regular one
				onPointerUp();

				if (SPDSettings.vibration()) {
					Game.vibrate(50);
				}
			}
		}
	}
	
	protected void onPointerDown() {}
	protected void onPointerUp() {}
	protected void onClick() {} //left click, default key type
	protected void onRightClick() {}
	protected void onMiddleClick() {}
	protected void onFocus( boolean focused ) {}
	protected boolean onLongClick() {
		return false;
	}

	protected String hoverText() {
		return null;
	}

	//TODO might be nice for more flexibility here
	private void alignTooltip( Tooltip tip ){
		tip.setPos(x, y-tip.height()-1);
		Camera cam = camera();
		//shift left if there's no room on the right
		if (tip.right() > (cam.width+cam.scroll.x)){
			tip.setPos(tip.left() - (tip.right() - (cam.width+cam.scroll.x)), tip.top());
		}
		//move to the bottom if there's no room on top
		if (tip.top() < 0){
			tip.setPos(tip.left(), bottom()+1);
		}
	}

	public void killTooltip(){
		if (hoverTip != null){
			hoverTip.killAndErase();
			hoverTip = null;
		}
	}
	
	@Override
	protected void layout() {
		hotArea.x = x;
		hotArea.y = y;
		hotArea.width = width;
		hotArea.height = height;
	}
	
	@Override
	public synchronized void destroy () {
		super.destroy();
		buttons.remove(this);
		if (focusedButton == this){
			focus(null);
		}
		KeyEvent.removeKeyListener( keyListener );
		killTooltip();
	}

	public void givePointerPriority(){
		hotArea.givePointerPriority();
	}
	
}
